package com.halcyon.uniplace.web;

import com.halcyon.uniplace.domain.Company;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.ApplicationService;
import com.halcyon.uniplace.support.EngineStubIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests of postings through the web layer, security, services and database:
 * TC-POS-008 to TC-POS-011.
 *
 * Run: cd portal && ./mvnw test -Dtest=PostingWebIntegrationTest
 */
@AutoConfigureMockMvc
class PostingWebIntegrationTest extends EngineStubIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ApplicationService applicationService;

    Company companyA;
    Posting postingA;
    User recruiterA;
    User recruiterB;
    Student applicant;
    User applicantUser;

    @BeforeEach
    void setUp() {
        companyA = company("QTech", CompanyStatus.APPROVED);
        postingA = openPosting(companyA, "Backend Intern", List.of("Java"), 3);
        recruiterA = recruiter(companyA);
        recruiterB = recruiter(company("Gulf Bank", CompanyStatus.APPROVED));
        applicant = student("3.20", List.of("Java"));
        applicantUser = studentUser(applicant);
        validDocuments(applicant);
    }

    private MockHttpServletRequestBuilder editRequest(Posting p, User by, String title, int seats) {
        return post("/recruiter/postings/{id}", p.getId())
                .param("title", title)
                .param("description", "A posting used in tests.")
                .param("requiredSkills", "Java")
                .param("niceToHaveSkills", "")
                .param("minGpa", "2.00")
                .param("minCredits", "30")
                .param("seats", String.valueOf(seats))
                .param("deadline", p.getDeadline().toString())
                .param("startDate", p.getStartDate().toString())
                .param("endDate", p.getEndDate().toString())
                .param("weeklyHours", "40")
                .param("monthlyAllowance", "3000")
                .with(user(by.getUsername()).roles("RECRUITER")).with(csrf());
    }

    private Posting reload(Posting p) {
        return postings.findById(p.getId()).orElseThrow();
    }

    // =====================================================================================
    // TC-POS-008 (POS-04): the application deadline is inclusive, until 23:59 of that day
    // =====================================================================================
    private Posting withDeadline(int daysFromToday) {
        postingA.setDeadline(today().plusDays(daysFromToday));
        return postings.save(postingA);
    }

    @Test
    void TC_POS_008_theDayBeforeTheDeadline_anApplicationIsAccepted() {
        Posting p = withDeadline(1);
        assertDoesNotThrow(() -> applicationService.submit(applicantUser, p.getId(), LETTER));
    }

    /** DEFECT CANDIDATE: boundary value "today is the deadline". */
    @Test
    void TC_POS_008_onTheDeadlineDay_anApplicationIsAccepted() {
        Posting p = withDeadline(0);
        assertDoesNotThrow(() -> applicationService.submit(applicantUser, p.getId(), LETTER),
                "the deadline day is still open");
        assertEquals(1, applications.count());
    }

    @Test
    void TC_POS_008_theDayAfterTheDeadline_anApplicationIsRefused() {
        Posting p = withDeadline(-1);
        assertThrows(com.halcyon.uniplace.service.BusinessRuleException.class,
                () -> applicationService.submit(applicantUser, p.getId(), LETTER));
        assertEquals(0, applications.count());
    }

    // =====================================================================================
    // TC-POS-009 (POS-04): postings of companies that are not approved are not offered to students
    // =====================================================================================
    @ParameterizedTest(name = "an OPEN posting of a {0} company is hidden from students and takes no applications")
    @EnumSource(value = CompanyStatus.class, names = {"PENDING", "SUSPENDED"})
    void TC_POS_009_postingOfAnUnapprovedCompany_isHidden_andRefusesApplications(CompanyStatus companyStatus)
            throws Exception {
        Posting hidden = openPosting(company("Hidden Co", companyStatus), "Hidden Intern", List.of("Java"), 1);

        String list = mvc.perform(get("/postings").with(user(applicantUser.getUsername()).roles("STUDENT")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertFalse(list.contains("Hidden Intern"), "the posting must not be listed");
        int pageStatus = mvc
                .perform(get("/postings/{id}", hidden.getId()).with(user(applicantUser.getUsername()).roles("STUDENT")))
                .andReturn().getResponse().getStatus();
        // POS-04 does not fix which refusal: "not found" and "access denied" both keep the posting hidden.
        assertTrue(pageStatus == 404 || pageStatus == 403,
                "the posting page must be refused with 404 or 403, but was " + pageStatus);
        assertThrows(com.halcyon.uniplace.service.BusinessRuleException.class,
                () -> applicationService.submit(applicantUser, hidden.getId(), LETTER));
        assertEquals(0, applications.count());
    }

    // =====================================================================================
    // TC-POS-010 (POS-05, USR-05, SEC-05): a recruiter cannot edit another company's posting
    // =====================================================================================
    @Test
    void TC_POS_010_anotherCompanysRecruiter_cannotOpenTheEditForm() throws Exception {
        mvc.perform(get("/recruiter/postings/{id}/edit", postingA.getId())
                        .with(user(recruiterB.getUsername()).roles("RECRUITER")))
                .andExpect(status().isForbidden());
    }

    /** DEFECT CANDIDATE: the request is sent directly, without using the (protected) edit form. */
    @Test
    void TC_POS_010_anotherCompanysRecruiter_cannotSaveChangesByDirectRequest() throws Exception {
        int httpStatus = mvc.perform(editRequest(postingA, recruiterB, "Changed by another company", 3))
                .andReturn().getResponse().getStatus();

        assertAll(
                () -> assertEquals("Backend Intern", reload(postingA).getTitle(), "the posting must be unchanged"),
                () -> assertEquals(403, httpStatus, "the request must be answered with access denied"));
    }

    // =====================================================================================
    // TC-POS-011 (POS-05): seats cannot be reduced below the number of accepted offers
    // =====================================================================================
    private void twoOffersAccepted() {
        postingA.setSeatsTaken(2);
        postingA = postings.save(postingA);
    }

    @Test
    void TC_POS_011_seatsEqualToAcceptedOffers_areAllowed() throws Exception {
        twoOffersAccepted();

        mvc.perform(editRequest(postingA, recruiterA, "Backend Intern", 2))
                .andExpect(status().is3xxRedirection());

        assertEquals(2, reload(postingA).getSeats());
    }

    /** DEFECT CANDIDATE: boundary value "one below the accepted offers". */
    @Test
    void TC_POS_011_seatsBelowAcceptedOffers_areRefused() throws Exception {
        twoOffersAccepted();

        mvc.perform(editRequest(postingA, recruiterA, "Backend Intern", 1));

        assertEquals(3, reload(postingA).getSeats(), "2 offers are accepted, so 1 seat must be refused");
    }
}
