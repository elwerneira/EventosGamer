package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
@SpringBootTest @AutoConfigureMockMvc @Transactional
class CommentModerationApiControllerTest {
    @Autowired MockMvc mvc;
    @Autowired AccountService accounts;
    @Autowired JwtService jwt;
    @Autowired EventCommentRepository comments;
    @Autowired CommentModerationRepository moderation;
    private String bearer(int player) {
        var account=accounts.loadUserByUsername("player"+player+"@eventos.test");
        return "Bearer "+jwt.issue(new UsernamePasswordAuthenticationToken(account,null,account.getAuthorities()));
    }
    @Test void pendingApprovalAndHidingControlBothCommunityReadPaths() throws Exception {
        mvc.perform(post("/api/eventos/1/comentarios").header("Authorization",bearer(2)).with(csrf().asHeader())
            .contentType("application/json").content("{\"body\":\"Opinión gamer respetuosa\"}"))
            .andExpect(status().isCreated());
        String id=comments.findTop50ByEventIdOrderByCreatedAtDesc(1).get(0).id;
        assertThat(moderation.findById(id).orElseThrow().status).isEqualTo(CommentModeration.Status.PENDING);
        mvc.perform(get("/api/eventos/1/comunidad").header("Authorization",bearer(2)))
            .andExpect(jsonPath("$.comments").isEmpty()).andExpect(jsonPath("$.commentCount").value(0));
        mvc.perform(get("/api/admin/comentarios").header("Authorization",bearer(1)))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].body").value("Opinión gamer respetuosa"));
        for(String decision:new String[]{"APPROVED","HIDDEN","APPROVED"}) {
            mvc.perform(put("/api/admin/comentarios/"+id).header("Authorization",bearer(1)).with(csrf().asHeader())
                .contentType("application/json").content("{\"decision\":\""+decision+"\",\"reason\":\"Revisión de prueba\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(decision));
            mvc.perform(get("/api/eventos/1/comunidad").header("Authorization",bearer(3)))
                .andExpect(jsonPath("$.commentCount").value(decision.equals("APPROVED")?1:0));
            mvc.perform(get("/eventos/1/comunidad").with(user("player3@eventos.test")))
                .andExpect(status().isOk()).andExpect(content().string(decision.equals("APPROVED")
                    ? containsString("Opinión gamer respetuosa") : not(containsString("Opinión gamer respetuosa"))));
        }
        assertThat(comments.findById(id)).isPresent();
    }
    @Test void privateApiRejectsMissingOrWrongRoleCsrfInvalidFieldsAndMissingComments() throws Exception {
        mvc.perform(get("/api/admin/comentarios")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/comentarios").header("Authorization",bearer(2))).andExpect(status().isForbidden());
        mvc.perform(put("/api/admin/comentarios/missing").header("Authorization",bearer(1))
            .contentType("application/json").content("{}")).andExpect(status().isForbidden());
        for(String payload:new String[]{"{}","{\"decision\":\"HIDDEN\",\"reason\":\" \"}",
                "{\"decision\":\"PENDING\",\"reason\":\"No válido\"}","{"}) {
            mvc.perform(put("/api/admin/comentarios/missing").header("Authorization",bearer(1)).with(csrf().asHeader())
                .contentType("application/json").content(payload)).andExpect(status().isBadRequest());
        }
        mvc.perform(put("/api/admin/comentarios/missing").header("Authorization",bearer(1)).with(csrf().asHeader())
            .contentType("application/json").content("{\"decision\":\"HIDDEN\",\"reason\":\"Prueba\"}"))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/admin/comentarios").header("Authorization",bearer(1)).param("status","INVALID"))
            .andExpect(status().isBadRequest());
    }
}
