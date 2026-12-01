package com.halcyon.uniplace.support;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

/**
 * Base class for Portal to Engine integration tests: the whole Spring context and database of
 * {@link IntegrationTest}, with the real EngineClient talking HTTP to a WireMock Engine.
 *
 * The Engine base URL is supplied through uniplace.engine.default-url, the same property the Portal
 * uses as the default of the "Engine base URL" setting. By default the stubbed Engine says the
 * student is eligible and returns a match score of 70; a test overrides what it needs.
 */
public abstract class EngineStubIntegrationTest extends IntegrationTest {

    protected static final String ELIGIBILITY = "/api/v1/eligibility";
    protected static final String MATCH = "/api/v1/match";

    protected static final String LETTER = "I am applying because this internship matches my studies in information "
            + "systems and my experience with databases in two course projects.";

    /** One server for the whole test run, because the cached Spring context keeps its URL. */
    protected static final WireMockServer ENGINE = new WireMockServer(options().dynamicPort());

    static {
        ENGINE.start();
    }

    @DynamicPropertySource
    static void engineUrl(DynamicPropertyRegistry registry) {
        registry.add("uniplace.engine.default-url", () -> ENGINE.baseUrl() + "/api/v1");
    }

    @BeforeEach
    void resetEngine() {
        ENGINE.resetAll();
        engineSaysEligible();
        engineScores(70);
    }

    protected void engineSaysEligible() {
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY)).willReturn(okJson("{\"eligible\":true,\"reasons\":[]}")));
    }

    protected void engineScores(int score) {
        ENGINE.stubFor(post(urlEqualTo(MATCH)).willReturn(okJson(scoreBody(score))));
    }

    protected static String scoreBody(int score) {
        return "{\"score\":" + score + ",\"matchedRequired\":[],\"missingRequired\":[],\"matchedNiceToHave\":[]}";
    }
}
