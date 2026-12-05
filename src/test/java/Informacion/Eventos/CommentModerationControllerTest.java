package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import static Informacion.Eventos.S6JpaFixtures.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
@SpringBootTest @AutoConfigureMockMvc @Transactional
class CommentModerationControllerTest {
    @Autowired MockMvc mvc;
    @Autowired EventCommentRepository comments;
    @Autowired CommentModerationRepository moderation;
    @Test void webRequiresAdministratorAndCsrfAndEscapesPendingContent() throws Exception {
        comments.saveAndFlush(comment("s7-web",1,"<script>alert(7)</script>",LocalDateTime.now()));
        moderation.saveAndFlush(new CommentModeration("s7-web"));
        mvc.perform(get("/admin/comentarios")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/comentarios").with(user("player2@eventos.test"))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/comentarios").with(user("player1@eventos.test").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(view().name("AdminComentarios"))
            .andExpect(content().string(containsString("&lt;script&gt;alert(7)&lt;/script&gt;")));
        mvc.perform(post("/admin/comentarios/s7-web").with(user("player1@eventos.test").roles("ADMIN"))
            .param("decision","APPROVED").param("reason","Texto escapado")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/comentarios/s7-web").with(user("player1@eventos.test").roles("ADMIN")).with(csrf())
            .param("decision","APPROVED").param("reason"," ")).andExpect(flash().attributeExists("error"));
        assertThat(moderation.findById("s7-web").orElseThrow().status).isEqualTo(CommentModeration.Status.PENDING);
        mvc.perform(post("/admin/comentarios/s7-web").with(user("player1@eventos.test").roles("ADMIN")).with(csrf())
            .param("decision","HIDDEN").param("reason","Prueba de contenido potencialmente ofensivo"))
            .andExpect(redirectedUrl("/admin/comentarios")).andExpect(flash().attributeExists("message"));
        mvc.perform(get("/admin/comentarios").param("status","HIDDEN").param("page","1")
            .with(user("player1@eventos.test").roles("ADMIN"))).andExpect(status().isOk());
    }
}
