package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JwtRefreshTests {
    @Autowired MockMvc mvc;
    @Autowired RefreshTokenRepository tokens;

    private ResultActions call(String path, String json) throws Exception {
        return mvc.perform(post("/api/auth/" + path).with(csrf().asHeader())
            .contentType("application/json").content(json));
    }

    private static String read(ResultActions result, String field) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$." + field);
    }

    private String login() throws Exception {
        return read(call("login", "{\"email\":\"player2@eventos.test\",\"password\":\"GamerDemo2026!\"}")
            .andExpect(status().isOk()), "refreshToken");
    }

    private static String body(String refreshToken) {
        return "{\"refreshToken\":\"" + refreshToken + "\"}";
    }

    @Test void renewalRotatesTheTokenAndReuseRevokesTheSession() throws Exception {
        String first = login();
        assertThat(tokens.findById(first)).isEmpty();
        var renewed = call("refresh", body(first)).andExpect(status().isOk());
        String second = read(renewed, "refreshToken");
        assertThat(second).isNotEqualTo(first);
        mvc.perform(get("/api/eventos/1").header("Authorization", "Bearer " + read(renewed, "accessToken")))
            .andExpect(status().isOk());
        call("refresh", body(first)).andExpect(status().isUnauthorized());
        call("refresh", body(second)).andExpect(status().isUnauthorized());
    }

    @Test void logoutRevokesAndInvalidRequestsAreRejected() throws Exception {
        String token = login();
        mvc.perform(post("/api/auth/refresh").contentType("application/json").content(body(token)))
            .andExpect(status().isForbidden());
        call("logout", body(token)).andExpect(status().isNoContent());
        call("refresh", body(token)).andExpect(status().isUnauthorized());
        call("refresh", "{}").andExpect(status().isBadRequest());
    }
}
