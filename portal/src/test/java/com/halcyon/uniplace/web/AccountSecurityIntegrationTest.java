package com.halcyon.uniplace.web;

import com.halcyon.uniplace.domain.Role;
import com.halcyon.uniplace.domain.User;
import com.halcyon.uniplace.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Accounts through the real login, session and web layers: TC-USR-007 to TC-USR-009.
 *
 * Run: cd portal && ./mvnw test -Dtest=AccountSecurityIntegrationTest
 */
@AutoConfigureMockMvc
class AccountSecurityIntegrationTest extends IntegrationTest {

    static final String PASSWORD = "Password123";

    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void createAccount() {
        users.save(new User("coord", encoder.encode(PASSWORD), Role.COORDINATOR, "Coord", null));
    }

    private User account() {
        return users.findByUsername("coord").orElseThrow();
    }

    private void failToLogIn(String typedUsername, int times) throws Exception {
        for (int i = 0; i < times; i++) {
            mvc.perform(formLogin("/login").user(typedUsername).password("wrong-password1"));
        }
    }

    // =====================================================================================
    // TC-USR-007 (USR-03): 5 failed logins lock the account for 15 minutes
    // =====================================================================================
    @Test
    void TC_USR_007_afterFourFailedLogins_theCorrectPasswordStillWorks() throws Exception {
        failToLogIn("coord", 4);

        mvc.perform(formLogin("/login").user("coord").password(PASSWORD)).andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    void TC_USR_007_afterFiveFailedLogins_theCorrectPasswordIsRefusedAsLocked() throws Exception {
        failToLogIn("coord", 5);

        mvc.perform(formLogin("/login").user("coord").password(PASSWORD))
                .andExpect(redirectedUrl("/login?error=locked"));
    }

    /** DEFECT CANDIDATE: the Portal logs in "COORD" as "coord", so failures typed that way must count too. */
    @ParameterizedTest(name = "five failed logins typed as [{0}] lock the account")
    @ValueSource(strings = {"COORD", "Coord", " coord "})
    void TC_USR_007_failedLoginsTypedWithOtherCaseOrSpaces_alsoLockTheAccount(String typed) throws Exception {
        // control: this spelling really is the same account
        mvc.perform(formLogin("/login").user(typed).password(PASSWORD)).andExpect(redirectedUrl("/dashboard"));

        failToLogIn(typed, 5);

        mvc.perform(formLogin("/login").user("coord").password(PASSWORD))
                .andExpect(redirectedUrl("/login?error=locked"));
    }

    // =====================================================================================
    // TC-USR-008 (USR-02): at least 10 characters including a digit, on create and on change
    // =====================================================================================
    private void changePassword(String next) throws Exception {
        mvc.perform(post("/account/password")
                        .param("current", PASSWORD).param("next", next).param("confirm", next)
                        .with(user("coord").roles("COORDINATOR")).with(csrf()))
                .andExpect(redirectedUrl("/account/password"));
    }

    private void createUser(String password) throws Exception {
        mvc.perform(post("/coordinator/users")
                        .param("username", "new.user").param("password", password).param("role", "RECRUITER")
                        .param("displayName", "New User")
                        .with(user("coord").roles("COORDINATOR")).with(csrf()))
                .andExpect(redirectedUrl("/coordinator/users"));
    }

    @ParameterizedTest(name = "create with [{0}] is refused")
    @ValueSource(strings = {"abcdefgh1", "abcdefghij"})
    void TC_USR_008_create_nineCharactersOrNoDigit_isRefused(String password) throws Exception {
        createUser(password);

        assertFalse(users.existsByUsername("new.user"));
    }

    @Test
    void TC_USR_008_create_tenCharactersWithADigit_isAccepted() throws Exception {
        createUser("abcdefghi1");

        assertTrue(users.existsByUsername("new.user"));
    }

    @Test
    void TC_USR_008_change_nineCharacters_isRefused() throws Exception {
        changePassword("abcdefgh1");

        assertTrue(encoder.matches(PASSWORD, account().getPasswordHash()), "the old password must remain");
    }

    @Test
    void TC_USR_008_change_tenCharactersWithADigit_isAccepted() throws Exception {
        changePassword("abcdefghi1");

        assertTrue(encoder.matches("abcdefghi1", account().getPasswordHash()));
    }

    /** DEFECT CANDIDATE: 10 characters but no digit. */
    @Test
    void TC_USR_008_change_tenCharactersWithoutADigit_isRefused() throws Exception {
        changePassword("abcdefghij");

        assertTrue(encoder.matches(PASSWORD, account().getPasswordHash()), "a password without a digit was accepted");
    }

    // =====================================================================================
    // TC-USR-009 (USR-04): logout invalidates the session
    // =====================================================================================
    /** DEFECT CANDIDATE: uses the "Log out" button of the page header, which posts to /account/logout. */
    @Test
    void TC_USR_009_afterLogOut_theOldSessionNoLongerGivesAccess() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc
                .perform(formLogin("/login").user("coord").password(PASSWORD))
                .andReturn().getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/dashboard").session(session)).andExpect(status().isOk());

        mvc.perform(post("/account/logout").session(session).with(csrf()));

        // A copy of the old session cookie is replayed: either the session is gone, or it must be anonymous.
        if (!session.isInvalid()) {
            mvc.perform(get("/dashboard").session(session)).andExpect(status().is3xxRedirection());
        }
    }
}
