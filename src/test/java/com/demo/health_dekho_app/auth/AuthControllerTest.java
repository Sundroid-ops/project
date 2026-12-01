package com.demo.health_dekho_app.auth;

import com.demo.health_dekho_app.auth.Controller.AuthController;
import com.demo.health_dekho_app.auth.DTO.LoginRequest;
import com.demo.health_dekho_app.auth.DTO.LoginResponse;
import com.demo.health_dekho_app.auth.DTO.SignupRequest;
import com.demo.health_dekho_app.auth.DTO.SignupResponse;
import com.demo.health_dekho_app.auth.Service.AuthService;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.auth.Service.CustomerService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private CustomerService customerService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .build();
    }

    // =========================
    // LOGIN TESTS
    // =========================

    @Test
    void login_shouldReturn200_whenCredentialsAreValid() throws Exception {

        LoginResponse response = mock(LoginResponse.class);

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@email.com",
                            "password": "password123"
                        }
                        """))
                .andExpect(status().isOk());

        verify(authService, times(1))
                .login(any(LoginRequest.class));
    }

    @Test
    void login_shouldNotCallService_whenJsonIsInvalid() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json }"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    // =========================
    // SIGNUP TESTS
    // =========================

    @Test
    void signup_shouldReturn201_whenCustomerIsRegistered() throws Exception {

        SignupResponse response = mock(SignupResponse.class);

        when(customerService.registerCustomer(any(SignupRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "customerName": "Test Customer",
                            "dateOfBirth": "2002-05-15",
                            "email": "test@email.com",
                            "address": "Bhubaneswar",
                            "phoneNumber": "9876543210"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(customerService, times(1))
                .registerCustomer(any(SignupRequest.class));
    }

    @Test
    void signup_shouldNotCallService_whenJsonIsInvalid() throws Exception {

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ invalid json }"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(customerService);
    }
}
