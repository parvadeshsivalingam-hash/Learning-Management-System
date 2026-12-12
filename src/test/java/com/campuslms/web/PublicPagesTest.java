package com.campuslms.web;

import com.campuslms.model.Role;
import com.campuslms.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicPagesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @BeforeEach
    void createStudent() {
        if (userService.findAll().stream().noneMatch(u -> u.getEmail().equals("mvc.student@campuslearn.com"))) {
            userService.createUser("MVC Student", "mvc.student@campuslearn.com", "Student@123", Role.STUDENT);
        }
    }

    @Test
    void homePageRendersWithoutCourses() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CampusLearn")));
    }

    @Test
    void catalogueAndAuthPagesRender() throws Exception {
        mockMvc.perform(get("/courses")).andExpect(status().isOk()).andExpect(view().name("catalog"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("auth/login"));
        mockMvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("auth/register"));
        mockMvc.perform(get("/verify-certificate")).andExpect(status().isOk())
                .andExpect(view().name("certificate/verify"));
    }

    @Test
    void protectedPagesRedirectAnonymousUsersToLogin() throws Exception {
        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/instructor/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void studentCanSignIn() throws Exception {
        mockMvc.perform(formLogin("/login").user("mvc.student@campuslearn.com").password("Student@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated().withUsername("mvc.student@campuslearn.com"));
    }

    @Test
    void studentCannotOpenAdminArea() throws Exception {
        mockMvc.perform(get("/admin/dashboard")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("mvc.student@campuslearn.com").roles("STUDENT")))
                .andExpect(status().isForbidden());
    }
}
