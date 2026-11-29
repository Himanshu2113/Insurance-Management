package com.demo.controller;

import com.demo.config.CustomerUserDetailsService;
import com.demo.config.SecurityConfig;
import com.demo.dto.CustomerResponse;
import com.demo.exception.GlobalExceptionHandler;
import com.demo.service.CustomerService;
import com.demo.service.PolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifies the session-cookie + CSRF security wiring without needing a database. */
@WebMvcTest(controllers = {AuthController.class, PolicyController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class AuthSecurityTest {

    private static final String EMAIL = "aarav.sharma@example.com";

    @Autowired MockMvc mockMvc;
    @Autowired PasswordEncoder passwordEncoder;

    @MockitoBean CustomerUserDetailsService userDetailsService;
    @MockitoBean CustomerService customerService;
    @MockitoBean PolicyService policyService;

    @BeforeEach
    void setUp() {
        when(userDetailsService.loadUserByUsername(anyString())).thenAnswer(inv ->
                User.withUsername(inv.getArgument(0, String.class))
                        .password(passwordEncoder.encode("Password@123"))
                        .roles("CUSTOMER").build());
        when(customerService.getProfile(anyString())).thenReturn(
                new CustomerResponse(1001L, "Aarav Sharma", EMAIL, LocalDate.of(1990, 4, 15), "9876501001", "Delhi"));
        when(policyService.listPolicies(anyString())).thenReturn(List.of());
    }

    @Test
    void protectedEndpointRejectsAnonymousUsersWith401() throws Exception {
        mockMvc.perform(get("/api/policies")).andExpect(status().isUnauthorized());
    }

    @Test
    void csrfEndpointIsPublicAndIssuesTheXsrfCookie() throws Exception {
        mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void loginWithoutCsrfTokenIsForbidden() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"Password@123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordReturns401WithMessage() throws Exception {
        mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void validationErrorsOnLoginReturn400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void loginCreatesSessionThatUnlocksProtectedEndpoints() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + EMAIL + "\",\"password\":\"Password@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session, "login must create an HTTP session");

        mockMvc.perform(get("/api/policies").session(session)).andExpect(status().isOk());
    }
}
