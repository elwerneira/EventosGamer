package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BrandControllerTest {
    @Autowired MockMvc mvc;
    @Autowired BrandRepository brands;
    @Autowired AccountRoleRepository roles;

    private RequestPostProcessor company() {
        return user("marca@empresa.test").roles("EMPRESA");
    }

    private String page(String url) throws Exception {
        return mvc.perform(get(url).with(company())).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
    }

    @Test void companyRegistersPublishesEditsAndDeletesItsBrand() throws Exception {
        mvc.perform(post("/registro").with(csrf()).param("name", "Marca").param("email", "marca@empresa.test")
            .param("password", "ClaveSegura123").param("company", "true"))
            .andExpect(redirectedUrl("/login?registered"));
        assertThat(roles.findById("marca@empresa.test").orElseThrow().role).isEqualTo(AccountRole.Role.EMPRESA);

        mvc.perform(post("/empresa/marcas").with(company()).with(csrf()).param("name", "<b>Turbo</b>")
            .param("message", "Periféricos").param("url", "https://example.com").param("showHome", "true")
            .param("showSearch", "true").param("showDetail", "true").param("eventIds", "1"))
            .andExpect(redirectedUrl("/empresa/marcas?saved"));
        String id = brands.findAll().get(0).id;
        assertThat(page("/")).contains("&lt;b&gt;Turbo&lt;/b&gt;").doesNotContain("<b>Turbo</b>", "VECTOR");
        assertThat(page("/eventos")).contains("Periféricos");
        assertThat(page("/eventos/1")).contains("Marcas presentes en este evento", "Periféricos");
        assertThat(page("/empresa/marcas")).contains("Periféricos");
        assertThat(page("/empresa/marcas/" + id)).contains("Editar marca", "https://example.com");

        mvc.perform(post("/empresa/marcas/" + id).with(company()).with(csrf()).param("name", "Turbo")
            .param("message", "Nuevo mensaje").param("_showHome", "on").param("_showSearch", "on")
            .param("_showDetail", "on").param("_eventIds", "on")).andExpect(redirectedUrl("/empresa/marcas?saved"));
        assertThat(page("/")).contains("VECTOR").doesNotContain("Nuevo mensaje");

        mvc.perform(post("/empresa/marcas").with(company()).with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/empresa/marcas/" + id).with(company()).with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/empresa/marcas/" + id + "/eliminar").with(company()).with(csrf()))
            .andExpect(redirectedUrl("/empresa/marcas?deleted"));
        assertThat(brands.count()).isZero();
    }

    @Test void regularUsersAndRequestsWithoutCsrfCannotPublishAdvertising() throws Exception {
        mvc.perform(get("/empresa/marcas")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/empresa/marcas").with(user("player2@eventos.test"))).andExpect(status().isForbidden());
        mvc.perform(post("/empresa/marcas").with(company())).andExpect(status().isForbidden());
    }
}
