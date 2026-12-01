package com.halcyon.uniplace.web;

import com.halcyon.uniplace.domain.Application;
import com.halcyon.uniplace.domain.ApplicationState;
import com.halcyon.uniplace.domain.Company;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.DocumentType;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Role;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.StudentDocument;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.DocumentService;
import com.halcyon.uniplace.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc access checks with the real Spring Security configuration, TC-USR-006: records and data
 * requested directly by URL, across roles, students and companies (USR-05, SEC-05).
 *
 * Run: cd portal && ./mvnw test -Dtest=AccessControlIntegrationTest
 */
@AutoConfigureMockMvc
class AccessControlIntegrationTest extends IntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired DocumentService documentService;

    Student owner;
    User ownerUser;
    User otherStudentUser;
    User ownRecruiter;
    User otherRecruiter;
    User coordinator;
    Application record;

    @BeforeEach
    void setUp() {
        Company companyA = company("QTech", CompanyStatus.APPROVED);
        Company companyB = company("Gulf Bank", CompanyStatus.APPROVED);
        Posting posting = openPosting(companyA, "Backend Intern", List.of("Java"), 2);
        owner = student("3.20", List.of("Java"));
        ownerUser = studentUser(owner);
        otherStudentUser = studentUser(student("3.10", List.of("Python")));
        ownRecruiter = recruiter(companyA);
        otherRecruiter = recruiter(companyB);
        coordinator = users.save(new User("coord", "{noop}unused", Role.COORDINATOR, "Coordinator", "c@test.qa"));
        record = application(owner, posting, ApplicationState.SUBMITTED, 70);
    }

    private static RequestPostProcessor as(User u) {
        return user(u.getUsername()).roles(u.getRole().name());
    }

    private MockHttpServletResponse open(User u, String url, Object... vars) throws Exception {
        return mvc.perform(get(url, vars).with(as(u))).andReturn().getResponse();
    }

    // =====================================================================================
    // TC-USR-006 (USR-05, SEC-05): application records
    // =====================================================================================
    @Test
    void TC_USR_006_ownerOwnCompanyAndCoordinator_canOpenTheApplication() throws Exception {
        for (User allowed : List.of(ownerUser, ownRecruiter, coordinator)) {
            mvc.perform(get("/applications/{id}", record.getId()).with(as(allowed))).andExpect(status().isOk());
        }
    }

    /** DEFECT CANDIDATE: a student types another student's application id into the address bar. */
    @Test
    void TC_USR_006_anotherStudent_getsAccessDenied_andSeesNothingOfTheApplication() throws Exception {
        assertDeniedAndNothingRevealed(open(otherStudentUser, "/applications/{id}", record.getId()));
    }

    /** DEFECT CANDIDATE: same check for a recruiter of another company. */
    @Test
    void TC_USR_006_anotherCompanysRecruiter_getsAccessDenied_andSeesNothingOfTheApplication() throws Exception {
        assertDeniedAndNothingRevealed(open(otherRecruiter, "/applications/{id}", record.getId()));
    }

    private void assertDeniedAndNothingRevealed(MockHttpServletResponse response) throws Exception {
        String body = response.getContentAsString();
        assertAll(
                () -> assertEquals(403, response.getStatus(), "access must be denied"),
                () -> assertFalse(body.contains(owner.getFullName()), "the student's name must not be revealed"),
                () -> assertFalse(body.contains(record.getLetter()), "the motivation letter must not be revealed"));
    }

    // =====================================================================================
    // TC-USR-006 (USR-05, SEC-05): reports contain the data of all students and companies
    // =====================================================================================
    @Test
    void TC_USR_006_coordinator_canOpenTheReports() throws Exception {
        mvc.perform(get("/coordinator/reports").with(as(coordinator))).andExpect(status().isOk());
    }

    /** DEFECT CANDIDATE: the link is only shown to the Coordinator, but the server must enforce it. */
    @ParameterizedTest(name = "GET {0} is refused to students and recruiters")
    @ValueSource(strings = {"/coordinator/reports", "/coordinator/reports/scores.csv"})
    void TC_USR_006_studentsAndRecruiters_cannotOpenCoordinatorReports(String url) throws Exception {
        int studentStatus = open(ownerUser, url).getStatus();
        int recruiterStatus = open(otherRecruiter, url).getStatus();

        assertAll(
                () -> assertEquals(403, studentStatus, "student on " + url),
                () -> assertEquals(403, recruiterStatus, "recruiter on " + url));
    }

    // =====================================================================================
    // TC-USR-006 (USR-05, SEC-05): uploaded documents
    // =====================================================================================
    private StudentDocument uploadedCv() {
        return documentService.upload(owner, DocumentType.CV, new MockMultipartFile("file", "cv.pdf",
                "application/pdf", "%PDF-1.4\nprivate CV\n%%EOF\n".getBytes()), null);
    }

    @Test
    void TC_USR_006_documentOfAStudent_isRefusedToAnotherStudent_andAllowedToItsOwner() throws Exception {
        StudentDocument cv = uploadedCv();

        mvc.perform(get("/documents/{id}", cv.getId()).with(as(otherStudentUser))).andExpect(status().isForbidden());
        mvc.perform(get("/documents/{id}", cv.getId()).with(as(ownerUser))).andExpect(status().isOk());
    }

    /** DEFECT CANDIDATE: the student never applied to the other recruiter's company. */
    @Test
    void TC_USR_006_documentOfAStudentWhoDidNotApplyToTheCompany_isRefusedToItsRecruiter() throws Exception {
        StudentDocument cv = uploadedCv();

        mvc.perform(get("/documents/{id}", cv.getId()).with(as(otherRecruiter))).andExpect(status().isForbidden());
    }
}
