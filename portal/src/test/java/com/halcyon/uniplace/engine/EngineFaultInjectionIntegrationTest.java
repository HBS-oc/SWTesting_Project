package com.halcyon.uniplace.engine;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.ApplicationService;
import com.halcyon.uniplace.service.BusinessRuleException;
import com.halcyon.uniplace.support.EngineStubIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Fault injection on the Portal to Engine seam: TC-APP-014 and TC-APP-015.
 *
 * REL-01: when the Engine is unreachable or answers with an error, the Portal refuses the operation
 * with a clear message. It never treats the student as eligible and never stores a score the Engine
 * did not give. A real "connection refused" is covered in {@link EngineDownIntegrationTest}.
 *
 * Run: cd portal && ./mvnw test -Dtest=EngineFaultInjectionIntegrationTest
 */
class EngineFaultInjectionIntegrationTest extends EngineStubIntegrationTest {

    enum EngineFault {
        SERVER_ERROR_500, UNAVAILABLE_503, VALIDATION_ERROR_400, MALFORMED_JSON, EMPTY_BODY, CONNECTION_RESET,
        /** Longer than the Portal's 10 second read timeout. */
        READ_TIMEOUT;

        ResponseDefinitionBuilder response(String lateButValidBody) {
            return switch (this) {
                case SERVER_ERROR_500 -> aResponse().withStatus(500);
                case UNAVAILABLE_503 -> aResponse().withStatus(503);
                case VALIDATION_ERROR_400 -> aResponse().withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"validation\",\"field\":\"gpa\",\"message\":\"must be between 0 and 4\"}");
                case MALFORMED_JSON -> okJson("{\"eligible\": tru");
                case EMPTY_BODY -> aResponse().withStatus(200).withHeader("Content-Type", "application/json");
                case CONNECTION_RESET -> aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER);
                case READ_TIMEOUT -> okJson(lateButValidBody).withFixedDelay(10_500);
            };
        }
    }

    @Autowired ApplicationService applicationService;

    Posting posting;
    User applicant;

    @BeforeEach
    void setUp() {
        posting = openPosting(company("QTech", CompanyStatus.APPROVED), "Backend Intern", List.of("Java"), 2);
        Student s = student("3.20", List.of("Java"));
        applicant = studentUser(s);
        validDocuments(s);
    }

    private BusinessRuleException submitAndCatchTheRefusal() {
        try {
            applicationService.submit(applicant, posting.getId(), LETTER);
            return null;
        } catch (BusinessRuleException ex) {
            return ex;
        }
    }

    private void assertRefusedAndNothingStored(String situation) {
        BusinessRuleException refusal = submitAndCatchTheRefusal();
        assertAll(situation,
                () -> assertNotNull(refusal, "the submission must be refused with a message"),
                () -> assertEquals(0, applications.count(), "no application may be stored; stored scores: "
                        + applications.findAll().stream().map(a -> String.valueOf(a.getMatchScore())).toList()));
    }

    // =====================================================================================
    // TC-APP-014 (REL-01, APP-04): the eligibility check fails -> never treat the student as eligible
    // =====================================================================================
    /** DEFECT CANDIDATE: only /eligibility fails; /match still works. */
    @ParameterizedTest(name = "eligibility fault {0}: the submission is refused")
    @EnumSource(EngineFault.class)
    void TC_APP_014_eligibilityCallFails_theSubmissionIsRefused(EngineFault fault) {
        ENGINE.stubFor(post(urlEqualTo(ELIGIBILITY))
                .willReturn(fault.response("{\"eligible\":true,\"reasons\":[]}")));

        assertRefusedAndNothingStored("eligibility fault " + fault);
    }

    // =====================================================================================
    // TC-APP-015 (REL-01, APP-04): the match call fails -> never store a score the Engine did not give
    // =====================================================================================
    /** DEFECT CANDIDATE: /eligibility works; only /match fails. */
    @ParameterizedTest(name = "match fault {0}: the submission is refused and no score is stored")
    @EnumSource(EngineFault.class)
    void TC_APP_015_matchCallFails_noApplicationAndNoInventedScoreIsStored(EngineFault fault) {
        ENGINE.stubFor(post(urlEqualTo(MATCH)).willReturn(fault.response(scoreBody(70))));

        assertRefusedAndNothingStored("match fault " + fault);
    }
}
