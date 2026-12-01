package com.halcyon.uniplace.service;

import com.halcyon.uniplace.domain.ApplicationState;
import com.halcyon.uniplace.domain.Company;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Role;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.support.EngineStubIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/**
 * Integration of the application service with the database, the settings and the Engine:
 * TC-APP-017 and TC-APP-018.
 *
 * Run: cd portal && ./mvnw test -Dtest=ApplicationSubmissionIntegrationTest
 */
@AutoConfigureMockMvc
class ApplicationSubmissionIntegrationTest extends EngineStubIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ApplicationService applicationService;
    @Autowired SettingsService settings;

    Company company;
    Student applicant;
    User applicantUser;

    @BeforeEach
    void setUp() {
        company = company("QTech", CompanyStatus.APPROVED);
        applicant = student("3.20", List.of("Java"));
        applicantUser = studentUser(applicant);
        validDocuments(applicant);
    }

    private Posting posting(String title) {
        return openPosting(company, title, List.of("Java"), 2);
    }

    // =====================================================================================
    // TC-APP-017 (APP-05): a double submit creates exactly one application
    // =====================================================================================
    /** DEFECT CANDIDATE: the second request arrives while the first is still waiting for the Engine. */
    @Test
    void TC_APP_017_twoSimultaneousSubmits_createExactlyOneApplication() throws Exception {
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY))
                .willReturn(okJson("{\"eligible\":true,\"reasons\":[]}").withFixedDelay(700)));
        Posting p = posting("Backend Intern");
        CyclicBarrier together = new CyclicBarrier(2);
        Callable<Boolean> submit = () -> {
            together.await(5, TimeUnit.SECONDS);
            applicationService.submit(applicantUser, p.getId(), LETTER);
            return true;
        };

        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<String> outcomes = new ArrayList<>();
        try {
            for (Future<Boolean> f : pool.invokeAll(List.of(submit, submit), 30, TimeUnit.SECONDS)) {
                try {
                    f.get();
                    outcomes.add("accepted");
                } catch (java.util.concurrent.ExecutionException ex) {
                    outcomes.add("refused: " + ex.getCause().getClass().getSimpleName());
                }
            }
        } finally {
            pool.shutdownNow();
        }

        assertEquals(1, applications.count(), "a double submit must create exactly one application " + outcomes);
    }

    // =====================================================================================
    // TC-APP-018 (APP-02, ADM-01): the active-application limit
    // =====================================================================================
    @Test
    void TC_APP_018_goodStandingStudentWithFiveActiveApplications_isRefusedASixth() {
        for (int i = 1; i <= 5; i++) {
            application(applicant, posting("Intern " + i), ApplicationState.SUBMITTED, 70);
        }
        Posting sixth = posting("Intern 6");

        assertThrows(BusinessRuleException.class,
                () -> applicationService.submit(applicantUser, sixth.getId(), LETTER));
        assertEquals(5, applications.count());
    }

    /** DEFECT CANDIDATE: APP-02 a student on PROBATION may have at most 2 active applications. */
    @Test
    void TC_APP_018_probationStudentWithTwoActiveApplications_isRefusedAThird() {
        Student onProbation = student("1.85", List.of("Java"));
        User probationUser = studentUser(onProbation);
        validDocuments(onProbation);
        application(onProbation, posting("Intern 1"), ApplicationState.SUBMITTED, 70);
        application(onProbation, posting("Intern 2"), ApplicationState.SHORTLISTED, 70);
        Posting third = posting("Intern 3");

        assertThrows(BusinessRuleException.class,
                () -> applicationService.submit(probationUser, third.getId(), LETTER),
                "a probation student with 2 active applications must be refused a third");
        assertEquals(2, applications.count());
    }

    /** DEFECT CANDIDATE: APP-02 limits ACTIVE applications; a withdrawn one is not active. */
    @Test
    void TC_APP_018_withdrawnApplications_doNotCountTowardTheActiveLimit() {
        for (int i = 1; i <= 5; i++) {
            application(applicant, posting("Intern " + i), ApplicationState.WITHDRAWN, 70);
        }
        Posting next = posting("Intern 6");

        assertDoesNotThrow(() -> applicationService.submit(applicantUser, next.getId(), LETTER),
                "the student has no active application");
    }

    /** DEFECT CANDIDATE: ADM-01 a changed limit applies immediately, without a restart. */
    @Test
    void TC_APP_018_loweredLimitInSettings_appliesToTheNextSubmission() throws Exception {
        users.save(new User("coord", "{noop}unused", Role.COORDINATOR, "Coordinator", "c@test.qa"));
        application(applicant, posting("Intern 1"), ApplicationState.SUBMITTED, 70);
        // The limit has been used once before the change, as on a running system.
        assertEquals(5, applicationService.activeLimitFor(applicant));

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/coordinator/settings")
                        .param(SettingsService.MAX_ACTIVE_GOOD, "1")
                        .with(user("coord").roles("COORDINATOR")).with(csrf()))
                .andExpect(redirectedUrl("/coordinator/settings"));
        assertEquals("1", settings.get(SettingsService.MAX_ACTIVE_GOOD), "the setting itself is saved");
        Posting next = posting("Intern 2");

        assertThrows(BusinessRuleException.class,
                () -> applicationService.submit(applicantUser, next.getId(), LETTER),
                "with a limit of 1 and 1 active application, a second one must be refused");
    }
}
