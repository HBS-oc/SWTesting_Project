package com.halcyon.uniplace.service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.convert.DurationStyle;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.halcyon.uniplace.domain.Application;
import static com.halcyon.uniplace.domain.ApplicationState.REJECTED;
import static com.halcyon.uniplace.domain.ApplicationState.SUBMITTED;
import static com.halcyon.uniplace.domain.ApplicationState.WITHDRAWN;
import com.halcyon.uniplace.domain.Company;
import com.halcyon.uniplace.domain.CompanyStatus;
import com.halcyon.uniplace.domain.Posting;
import com.halcyon.uniplace.domain.Role;
import com.halcyon.uniplace.domain.Student;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.engine.EngineClient;
import com.halcyon.uniplace.engine.EngineDtos.EligibilityResult;
import com.halcyon.uniplace.engine.EngineDtos.MatchResult;
import com.halcyon.uniplace.repository.AuditRepository;
import com.halcyon.uniplace.security.LoginAttemptService;
import com.halcyon.uniplace.support.IntegrationTest;

/**
 * White-box JUnit 5 tests for the designed test cases:
 * TC-USR-003, TC-USR-004, TC-USR-005, TC-POS-005, TC-POS-006, TC-POS-007,
 * TC-APP-005, TC-APP-006, TC-APP-007, TC-APP-008.
 *
 * Every expected value comes from the Requirements document, not from reading what the code does.
 * A test marked "DEFECT CANDIDATE" is written to FAIL if the Portal violates the requirement:
 * reproduce it on the running system, file the issue, then tag the test with @Disabled("#issue").
 *
 * Run: cd portal && ./mvnw test -Dtest=DesignedTestCasesTest
 */
class DesignedTestCasesTest extends IntegrationTest {

    static final String LETTER = "I am applying because this internship matches my studies in information systems "
            + "and my experience with databases in two course projects.";

    @Autowired LoginAttemptService loginAttempts;
    @Autowired AccessGuard guard;
    @Autowired PostingService postingService;
    @Autowired ApplicationService applicationService;
    @Autowired AuditRepository audit;
    @MockBean EngineClient engine;

    Company companyA;
    Company companyB;
    Posting postingA;
    Posting postingB;
    Student studentA;
    Student studentB;
    User studentUserA;
    User studentUserB;
    User recruiterA;
    User recruiterB;
    User coordinator;

    @BeforeEach
    void setUp() {
        companyA = company("QTech", CompanyStatus.APPROVED);
        companyB = company("Gulf Bank", CompanyStatus.APPROVED);
        postingA = openPosting(companyA, "Backend Intern", List.of("Java"), 2);
        postingB = openPosting(companyB, "Risk Intern", List.of("Python"), 2);
        studentA = student("3.20", List.of("Java"));
        studentB = student("3.10", List.of("Python"));
        studentUserA = studentUser(studentA);
        studentUserB = studentUser(studentB);
        recruiterA = recruiter(companyA);
        recruiterB = recruiter(companyB);
        coordinator = users.save(new User("coord", "{noop}unused", Role.COORDINATOR, "Coordinator", "c@test.qa"));
        validDocuments(studentA);
        validDocuments(studentB);
        when(engine.checkEligibility(any())).thenReturn(EligibilityResult.ok());
        when(engine.match(any())).thenReturn(new MatchResult(70, List.of("Java"), List.of(), List.of()));
    }

    // =====================================================================================
    // TC-USR-003 (USR-03): 5 consecutive failed logins lock the account for 15 minutes
    // =====================================================================================

    private User account(String username) {
        return users.save(new User(username, "{noop}unused", Role.COORDINATOR, "Test User", username + "@test.qa"));
    }

    @Test
    void TC_USR_003_fourFailedLogins_doNotLockTheAccount() {
        account("lockme");
        for (int i = 0; i < 4; i++) {
            loginAttempts.failed("lockme");
        }
        User u = users.findByUsername("lockme").orElseThrow();
        assertNull(u.getLockedUntil(), "4 failures must not lock the account");
        assertEquals(4, u.getFailedAttempts());
    }

    @Test
    void TC_USR_003_fifthFailedLogin_locksTheAccountForFifteenMinutes() {
        account("lockme");
        LocalDateTime before = LocalDateTime.now(clock);
        for (int i = 0; i < 5; i++) {
            loginAttempts.failed("lockme");
        }
        LocalDateTime after = LocalDateTime.now(clock);

        User u = users.findByUsername("lockme").orElseThrow();
        assertNotNull(u.getLockedUntil(), "the 5th consecutive failure must lock the account");
        assertFalse(u.getLockedUntil().isBefore(before.plusMinutes(15)), "locked for at least 15 minutes");
        assertFalse(u.getLockedUntil().isAfter(after.plusMinutes(15)), "locked for at most 15 minutes");
    }

    @Test
    void TC_USR_003_successfulLogin_resetsTheFailureCounter() {
        account("lockme");
        for (int i = 0; i < 4; i++) {
            loginAttempts.failed("lockme");
        }
        loginAttempts.succeeded("lockme");
        loginAttempts.failed("lockme");

        User u = users.findByUsername("lockme").orElseThrow();
        assertNull(u.getLockedUntil(), "failures must be CONSECUTIVE: a success resets the count");
        assertEquals(1, u.getFailedAttempts());
    }

    // =====================================================================================
    // TC-USR-004 (USR-04): session expires after 30 minutes of inactivity
    //
    // The Portal has no "session validation method" with an injectable time provider: the
    // timeout is the servlet container setting server.servlet.session.timeout. The white-box
    // check is therefore on that configuration value (see note in the report: adjust the
    // test case wording to "configuration review").
    // =====================================================================================

    private static Duration configuredSessionTimeout() throws IOException {
        Properties props = new Properties();
        // src/test/resources/application.properties shadows the main one on the classpath, so read the main file.
        try (InputStream in = Files.newInputStream(Path.of("src/main/resources/application.properties"))) {
            props.load(in);
        }
        String value = props.getProperty("server.servlet.session.timeout");
        assertNotNull(value, "server.servlet.session.timeout must be configured");
        return DurationStyle.detectAndParse(value.trim());
    }

    @Test
    void TC_USR_004_sessionTimeoutIsExactlyThirtyMinutes() throws IOException {
        assertEquals(Duration.ofMinutes(30), configuredSessionTimeout());
    }

    @Test
    void TC_USR_004_boundary_29MinutesInactiveIsValid_30MinutesIsExpired() throws IOException {
        Duration timeout = configuredSessionTimeout();
        assertTrue(Duration.ofMinutes(29).compareTo(timeout) < 0, "29 minutes of inactivity: still valid");
        assertTrue(Duration.ofMinutes(30).compareTo(timeout) >= 0, "30 minutes of inactivity: expired");
    }

    // =====================================================================================
    // TC-USR-005 (USR-05): access rules by role and ownership (AccessGuard)
    // =====================================================================================

    private Application applicationOf(Student s, Posting p) {
        return application(s, p, SUBMITTED, 70);
    }

    @Test
    void TC_USR_005_studentCanViewOwnApplication() {
        Application own = applicationOf(studentA, postingA);
        assertTrue(guard.canView(studentUserA, own));
        guard.assertCanView(studentUserA, own);
        guard.assertStudentOwns(studentUserA, own);
    }

    @Test
    void TC_USR_005_studentCannotViewAnotherStudentsApplication() {
        Application other = applicationOf(studentB, postingB);
        assertFalse(guard.canView(studentUserA, other));
        assertThrows(ForbiddenException.class, () -> guard.assertCanView(studentUserA, other));
        assertThrows(ForbiddenException.class, () -> guard.assertStudentOwns(studentUserA, other));
    }

    @Test
    void TC_USR_005_recruiterCanViewAndManageOwnCompanyApplications() {
        Application own = applicationOf(studentA, postingA);
        assertTrue(guard.canView(recruiterA, own));
        guard.assertRecruiterOwns(recruiterA, own);
    }

    @Test
    void TC_USR_005_recruiterCannotAccessAnotherCompanysApplication() {
        Application other = applicationOf(studentB, postingB);
        assertFalse(guard.canView(recruiterA, other));
        assertThrows(ForbiddenException.class, () -> guard.assertRecruiterOwns(recruiterA, other));
    }

    @Test
    void TC_USR_005_coordinatorCanViewEveryApplication() {
        assertTrue(guard.canView(coordinator, applicationOf(studentA, postingA)));
        assertTrue(guard.canView(coordinator, applicationOf(studentB, postingB)));
    }

    @Test
    void TC_USR_005_studentAndCoordinatorAreNotRecruiters() {
        assertThrows(ForbiddenException.class, () -> guard.assertRecruiterOwns(studentUserA, postingA));
        assertThrows(ForbiddenException.class, () -> guard.assertRecruiterOwns(coordinator, postingA));
    }

    // =====================================================================================
    // TC-POS-005 (POS-01): seats between 1 and 20, boundary values 0, 1, 20, 21
    // =====================================================================================

    private PostingForm validForm() {
        PostingForm f = new PostingForm();
        f.setTitle("Data Intern");
        f.setDescription("Work with the data team.");
        f.setRequiredSkills("Java");
        f.setNiceToHaveSkills("SQL");
        f.setMinGpa(new BigDecimal("2.00"));
        f.setMinCredits(30);
        f.setSeats(1);
        f.setDeadline(today().plusDays(10));
        f.setStartDate(today().plusDays(30));
        f.setEndDate(today().plusDays(30).plusMonths(3));
        f.setWeeklyHours(40);
        f.setMonthlyAllowance(new BigDecimal("3000"));
        return f;
    }

    @ParameterizedTest(name = "seats = {0} is accepted")
    @ValueSource(ints = {1, 20})
    void TC_POS_005_seatsAtTheLimits_areAccepted(int seats) {
        PostingForm f = validForm();
        f.setSeats(seats);
        Posting created = postingService.create(recruiterA, f);
        assertEquals(seats, created.getSeats());
    }

    @ParameterizedTest(name = "seats = {0} is refused")
    @ValueSource(ints = {0, 21})
    void TC_POS_005_seatsOutsideTheLimits_areRefused(int seats) {
        PostingForm f = validForm();
        f.setSeats(seats);
        long before = postings.count();
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> postingService.create(recruiterA, f));
        assertTrue(ex.getMessage().contains("between 1 and 20"), ex.getMessage());
        assertEquals(before, postings.count(), "a refused posting must not be stored");
    }

    // =====================================================================================
    // TC-POS-006 (POS-02): the deadline is today or later
    // =====================================================================================

    @Test
    void TC_POS_006_deadlineYesterday_isRefused() {
        PostingForm f = validForm();
        f.setDeadline(today().minusDays(1));
        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () -> postingService.create(recruiterA, f));
        assertTrue(ex.getMessage().contains("today or later"), ex.getMessage());
    }

    @Test
    void TC_POS_006_deadlineToday_isAccepted() {
        PostingForm f = validForm();
        f.setDeadline(today());
        assertEquals(today(), postingService.create(recruiterA, f).getDeadline());
    }

    @Test
    void TC_POS_006_deadlineTomorrow_isAccepted() {
        PostingForm f = validForm();
        f.setDeadline(today().plusDays(1));
        assertEquals(today().plusDays(1), postingService.create(recruiterA, f).getDeadline());
    }

    // =====================================================================================
    // TC-POS-007 (POS-05): a recruiter edits only postings of their own company
    // =====================================================================================

    @Test
    void TC_POS_007_recruiterMayManageAPostingOfTheirOwnCompany() {
        guard.assertRecruiterOwns(recruiterA, postingA);
        guard.assertRecruiterOwns(recruiterB, postingB);
    }

    @Test
    void TC_POS_007_recruiterIsRefusedAPostingOfAnotherCompany() {
        assertThrows(ForbiddenException.class, () -> guard.assertRecruiterOwns(recruiterA, postingB));
        assertThrows(ForbiddenException.class, () -> guard.assertRecruiterOwns(recruiterB, postingA));
    }

    // =====================================================================================
    // TC-APP-005 (APP-03): one active application per posting; re-apply after WITHDRAWN or REJECTED
    // =====================================================================================

    @Test
    void TC_APP_005_activeApplicationForTheSamePosting_isRejected() {
        application(studentA, postingA, SUBMITTED, 70);
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> applicationService.submit(studentUserA, postingA.getId(), LETTER));
        assertTrue(ex.getMessage().contains("already have an active application"), ex.getMessage());
        assertEquals(1, applications.count());
    }

    @Test
    void TC_APP_005_noExistingApplication_isPermitted() {
        Application created = applicationService.submit(studentUserA, postingA.getId(), LETTER);
        assertEquals(SUBMITTED, created.getState());
        assertEquals(1, applications.count());
    }

    @Test
    void TC_APP_005_afterWithdrawn_theStudentMayApplyAgain() {
        application(studentA, postingA, WITHDRAWN, 70);
        Application created = applicationService.submit(studentUserA, postingA.getId(), LETTER);
        assertEquals(SUBMITTED, created.getState());
    }

    /** DEFECT CANDIDATE: APP-03 allows a new application after REJECTED while the posting is OPEN. */
    @Test
    void TC_APP_005_afterRejected_theStudentMayApplyAgain() {
        application(studentA, postingA, REJECTED, 70);
        Application created = applicationService.submit(studentUserA, postingA.getId(), LETTER);
        assertEquals(SUBMITTED, created.getState());
    }
}   