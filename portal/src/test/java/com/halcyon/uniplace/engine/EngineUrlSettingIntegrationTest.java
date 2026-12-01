package com.halcyon.uniplace.engine;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Role;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.ApplicationService;
import com.halcyon.uniplace.service.SettingsService;
import com.halcyon.uniplace.support.EngineStubIntegrationTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/**
 * TC-APP-016: changing the "Engine base URL" setting redirects the Portal's next Engine call.
 *
 * Run: cd portal && ./mvnw test -Dtest=EngineUrlSettingIntegrationTest
 */
@AutoConfigureMockMvc
class EngineUrlSettingIntegrationTest extends EngineStubIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ApplicationService applicationService;
    @Autowired SettingsService settings;

    final WireMockServer newEngine = new WireMockServer(options().dynamicPort());

    @BeforeEach
    void startSecondEngine() {
        newEngine.start();
        newEngine.stubFor(post(urlEqualTo(ELIGIBILITY)).willReturn(okJson("{\"eligible\":true,\"reasons\":[]}")));
        newEngine.stubFor(post(urlEqualTo(MATCH)).willReturn(okJson(scoreBody(95))));
    }

    @AfterEach
    void stopSecondEngine() {
        newEngine.stop();
    }

    // =====================================================================================
    // TC-APP-016 (ADM-01, APP-04): a new Engine base URL applies immediately, without a restart
    // =====================================================================================
    /** DEFECT CANDIDATE. */
    @Test
    void TC_APP_016_changedEngineBaseUrl_isUsedByTheNextSubmission_withoutRestart() throws Exception {
        users.save(new User("coord", "{noop}unused", Role.COORDINATOR, "Coordinator", "c@test.qa"));
        Posting posting = openPosting(company("QTech", CompanyStatus.APPROVED), "Backend Intern", List.of("Java"), 2);
        Student s = student("3.20", List.of("Java"));
        User u = studentUser(s);
        validDocuments(s);
        String newUrl = newEngine.baseUrl() + "/api/v1";

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/coordinator/settings")
                        .param(SettingsService.ENGINE_BASE_URL, newUrl)
                        .with(user("coord").roles("COORDINATOR")).with(csrf()))
                .andExpect(redirectedUrl("/coordinator/settings"));
        assertEquals(newUrl, settings.engineBaseUrl(), "the setting itself is saved");

        int score = applicationService.submit(u, posting.getId(), LETTER).getMatchScore();

        assertAll(
                () -> newEngine.verify(1, postRequestedFor(urlEqualTo(ELIGIBILITY))),
                () -> newEngine.verify(1, postRequestedFor(urlEqualTo(MATCH))),
                () -> ENGINE.verify(0, postRequestedFor(urlEqualTo(ELIGIBILITY))),
                () -> assertEquals(95, score, "the score must come from the newly configured Engine"));
    }
}
