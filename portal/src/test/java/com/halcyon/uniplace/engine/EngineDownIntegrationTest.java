package com.halcyon.uniplace.engine;

import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.service.ApplicationService;
import com.halcyon.uniplace.service.BusinessRuleException;
import com.halcyon.uniplace.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * TC-APP-014 with the Engine stopped: nothing listens on the Engine base URL, so every call gets a
 * real "connection refused".
 *
 * Run: cd portal && ./mvnw test -Dtest=EngineDownIntegrationTest
 */
class EngineDownIntegrationTest extends IntegrationTest {

    @DynamicPropertySource
    static void nothingListens(DynamicPropertyRegistry registry) {
        int port = unusedPort();
        registry.add("uniplace.engine.default-url", () -> "http://127.0.0.1:" + port + "/api/v1");
    }

    private static int unusedPort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Autowired ApplicationService applicationService;

    // =====================================================================================
    // TC-APP-014 (REL-01, APP-04): the Engine is unreachable -> the application is refused
    // =====================================================================================
    /** DEFECT CANDIDATE. */
    @Test
    void TC_APP_014_engineStopped_theSubmissionIsRefused_andNothingIsStored() {
        Posting posting = openPosting(company("QTech", CompanyStatus.APPROVED), "Backend Intern", List.of("Java"), 2);
        Student s = student("3.20", List.of("Java"));
        User u = studentUser(s);
        validDocuments(s);
        String letter = "I am applying because this internship matches my studies in information systems and my "
                + "experience with databases in two course projects.";

        BusinessRuleException refusal = null;
        try {
            applicationService.submit(u, posting.getId(), letter);
        } catch (BusinessRuleException ex) {
            refusal = ex;
        }

        BusinessRuleException result = refusal;
        assertAll("Engine stopped",
                () -> assertNotNull(result, "the submission must be refused with a message"),
                () -> assertEquals(0, applications.count(), "no application may be stored"));
    }
}
