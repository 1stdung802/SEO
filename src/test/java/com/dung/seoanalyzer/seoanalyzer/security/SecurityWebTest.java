package com.dung.seoanalyzer.seoanalyzer.security;

import com.dung.seoanalyzer.seoanalyzer.controller.AnalysisApiController;
import com.dung.seoanalyzer.seoanalyzer.controller.AuthController;
import com.dung.seoanalyzer.seoanalyzer.controller.PageController;
import com.dung.seoanalyzer.seoanalyzer.service.AnalysisService;
import com.dung.seoanalyzer.seoanalyzer.service.ReportViewService;
import com.dung.seoanalyzer.seoanalyzer.service.SuggestionService;
import com.dung.seoanalyzer.seoanalyzer.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử cấu hình bảo mật ở tầng web: ai được vào đâu, CSRF, và việc truyền
 * đúng người dùng đang đăng nhập xuống tầng nghiệp vụ. Tầng nghiệp vụ được giả lập (mock).
 */
@WebMvcTest(controllers = {PageController.class, AnalysisApiController.class, AuthController.class})
@Import(SecurityConfig.class)
class SecurityWebTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AnalysisService analysisService;
    @MockitoBean
    private SuggestionService suggestionService;
    @MockitoBean
    private ReportViewService viewService;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private AppUserDetailsService userDetailsService;

    @Test
    void anonymousIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/history"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void apiWithoutCredentialsReturns401() throws Exception {
        mvc.perform(get("/api/history")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "alice")
    void apiPassesSignedInUserToService() throws Exception {
        mvc.perform(get("/api/history")).andExpect(status().isOk());
        verify(analysisService).history(null, "alice");
    }

    @Test
    @WithMockUser(username = "alice")
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/analyze").param("url", "https://example.com"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void analysisOfAnotherUserLooksLikeNotFound() throws Exception {
        when(viewService.result(99L, "alice")).thenThrow(new NoSuchElementException("Không tìm thấy lần phân tích số 99."));
        mvc.perform(get("/analysis/99")).andExpect(status().isNotFound());
    }

    @Test
    void validRegistrationRedirectsToLogin() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "dung")
                        .param("password", "matkhau123")
                        .param("confirmPassword", "matkhau123"))
                .andExpect(redirectedUrl("/login?registered"));
        verify(userService).register("dung", "matkhau123", "matkhau123");
    }
}
