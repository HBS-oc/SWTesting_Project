package com.halcyon.uniplace.engine;

import com.halcyon.uniplace.domain.Application;
import com.halcyon.uniplace.domain.Company;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.DocumentType;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.ApplicationService;
import com.halcyon.uniplace.service.DocumentService;
import com.halcyon.uniplace.service.NotEligibleException;
import com.halcyon.uniplace.support.EngineStubIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests of the application submission seam between the Portal and the Engine:
 * TC-APP-009 to TC-APP-013. The JSON the Portal really sends is checked against engine/openapi.yaml.
 *
 * Every expected value comes from the Requirements document and the Engine contract. A test marked
 * "DEFECT CANDIDATE" is written to FAIL if the Portal violates the requirement.
 *
 * Run: cd portal && ./mvnw test -Dtest=PortalEngineContractIntegrationTest
 */
@AutoConfigureMockMvc
class PortalEngineContractIntegrationTest extends EngineStubIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ApplicationService applicationService;
    @Autowired DocumentService documentService;

    Company company;
    Posting posting;

    @BeforeEach
    void setUp() {
        company = company("QTech", CompanyStatus.APPROVED);
        posting = openPosting(company, "Backend Intern", List.of("Java"), 2);
    }

    // =====================================================================================
    // TC-APP-009 (APP-04, POS-01): the eligibility request carries the student's data and THIS posting's minimums
    // =====================================================================================
    @Test
    void TC_APP_009_eligibilityRequest_carriesStudentDataDocumentsAndDate() {
        Student s = student("3.20", List.of("Java"));
        User u = studentUser(s);
        validDocuments(s);

        applicationService.submit(u, posting.getId(), LETTER);

        ENGINE.verify(1, postRequestedFor(urlEqualTo(ELIGIBILITY))
                .withRequestBody(equalToJson("{\"gpa\":3.20,\"creditsCompleted\":60,\"standing\":\"GOOD\","
                        + "\"minCredits\":30,\"asOf\":\"" + today() + "\"}", true, true))
                .withRequestBody(matchingJsonPath("$.documents[?(@.type == 'CV' && @.sizeBytes == 100000)]"))
                .withRequestBody(matchingJsonPath("$.documents[?(@.type == 'TRANSCRIPT' && @.issueDate == '"
                        + today().minusDays(30) + "')]")));
    }

    /** DEFECT CANDIDATE: POS-01 the minimum GPA is per posting; the Settings value is only the default of a new one. */
    @Test
    void TC_APP_009_eligibilityRequest_sendsThePostingsMinimumGpa_notTheSettingsDefault() {
        posting.setMinGpa(new BigDecimal("3.50"));
        postings.save(posting);
        Student s = student("3.20", List.of("Java"));
        User u = studentUser(s);
        validDocuments(s);

        applicationService.submit(u, posting.getId(), LETTER);

        ENGINE.verify(postRequestedFor(urlEqualTo(ELIGIBILITY))
                .withRequestBody(equalToJson("{\"minGpa\":3.50}", true, true)));
    }

    // =====================================================================================
    // TC-APP-010 (APP-04): the eligibility request carries the number of prior internships
    // =====================================================================================
    /** DEFECT CANDIDATE: without priorInternships the Engine's PROBATION rule (at most 1) can never fire. */
    @Test
    void TC_APP_010_eligibilityRequest_sendsPriorInternships_ofAStudentOnProbation() {
        Student s = student("1.85", List.of("Java"));
        s.setPriorInternships(2);
        students.save(s);
        User u = studentUser(s);
        validDocuments(s);
        posting.setMinGpa(new BigDecimal("1.50"));
        postings.save(posting);

        applicationService.submit(u, posting.getId(), LETTER);

        ENGINE.verify(postRequestedFor(urlEqualTo(ELIGIBILITY))
                .withRequestBody(matchingJsonPath("$.standing", equalTo("PROBATION")))
                .withRequestBody(matchingJsonPath("$.priorInternships", equalTo("2"))));
    }

    // =====================================================================================
    // TC-APP-011 (APP-04): a not-eligible answer refuses the application and shows every reason
    // =====================================================================================
    private void engineSaysNotEligible() {
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY)).willReturn(okJson(
                "{\"eligible\":false,\"reasons\":[\"GPA is below the minimum\",\"CV is missing\"]}")));
    }

    @Test
    void TC_APP_011_notEligible_storesNoApplication_andKeepsEveryReason() {
        engineSaysNotEligible();
        User u = studentUser(student("3.20", List.of("Java")));

        NotEligibleException ex = assertThrows(NotEligibleException.class,
                () -> applicationService.submit(u, posting.getId(), LETTER));

        assertEquals(List.of("GPA is below the minimum", "CV is missing"), ex.getReasons());
        assertEquals(0, applications.count());
        ENGINE.verify(0, postRequestedFor(urlEqualTo(MATCH)));
    }

    /** DEFECT CANDIDATE: APP-04 "refuse and show every reason" to the student. */
    @Test
    void TC_APP_011_notEligible_thePostingPageShowsEveryReason() throws Exception {
        engineSaysNotEligible();
        User u = studentUser(student("3.20", List.of("Java")));

        MvcResult refused = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/postings/{id}/apply", posting.getId())
                        .param("letter", LETTER)
                        .with(user(u.getUsername()).roles("STUDENT")).with(csrf()))
                .andReturn();
        String page = mvc.perform(get("/postings/{id}", posting.getId())
                        .flashAttrs(refused.getFlashMap())
                        .with(user(u.getUsername()).roles("STUDENT")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertTrue(page.contains("You are not eligible for this posting"), "the refusal itself is shown");
        assertAll("every reason from the Engine is on the page",
                () -> assertTrue(page.contains("GPA is below the minimum"), "first reason is missing from the page"),
                () -> assertTrue(page.contains("CV is missing"), "second reason is missing from the page"));
    }

    // =====================================================================================
    // TC-APP-012 (APP-04): the stored match score is the one the Engine gave for THIS student
    // =====================================================================================
    /** DEFECT CANDIDATE: two students with different skills apply to the same posting. */
    @Test
    void TC_APP_012_secondApplicant_getsTheirOwnMatchScore_fromTheEngine() {
        ENGINE.stubFor(post(urlEqualTo(MATCH)).withRequestBody(matchingJsonPath("$.studentSkills[?(@ == 'Java')]"))
                .willReturn(okJson(scoreBody(100))));
        ENGINE.stubFor(post(urlEqualTo(MATCH)).withRequestBody(matchingJsonPath("$.studentSkills[?(@ == 'Cooking')]"))
                .willReturn(okJson(scoreBody(0))));
        Student strong = student("3.20", List.of("Java"));
        Student weak = student("3.20", List.of("Cooking"));
        User strongUser = studentUser(strong);
        User weakUser = studentUser(weak);
        validDocuments(strong);
        validDocuments(weak);

        Application first = applicationService.submit(strongUser, posting.getId(), LETTER);
        Application second = applicationService.submit(weakUser, posting.getId(), LETTER);

        assertAll(
                () -> assertEquals(100, applications.findById(first.getId()).orElseThrow().getMatchScore()),
                () -> assertEquals(0, applications.findById(second.getId()).orElseThrow().getMatchScore(),
                        "the second student must not be given the first student's score"),
                () -> ENGINE.verify(2, postRequestedFor(urlEqualTo(MATCH))));
    }

    // =====================================================================================
    // TC-APP-013 (APP-04, STU-04): documents uploaded after a refusal are sent on the next attempt
    // =====================================================================================
    private static MockMultipartFile pdf(String name) {
        return new MockMultipartFile("file", name, "application/pdf", "%PDF-1.4\ntest\n%%EOF\n".getBytes());
    }

    /** DEFECT CANDIDATE: the eligibility check must use the student's current documents. */
    @Test
    void TC_APP_013_documentsUploadedAfterARefusal_areSentToTheEngine() {
        // This stubbed Engine accepts only a request that contains at least one document.
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY))
                .willReturn(okJson("{\"eligible\":false,\"reasons\":[\"CV is missing\"]}")));
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY)).withRequestBody(matchingJsonPath("$.documents[0]"))
                .willReturn(okJson("{\"eligible\":true,\"reasons\":[]}")));
        Student s = student("3.20", List.of("Java"));
        User u = studentUser(s);
        assertThrows(NotEligibleException.class, () -> applicationService.submit(u, posting.getId(), LETTER));

        documentService.upload(s, DocumentType.CV, pdf("cv.pdf"), null);
        documentService.upload(s, DocumentType.TRANSCRIPT, pdf("transcript.pdf"), today().minusDays(10));

        assertDoesNotThrow(() -> applicationService.submit(u, posting.getId(), LETTER),
                "after uploading both documents the Engine must receive them");
        assertEquals(1, applications.count());
    }
}
