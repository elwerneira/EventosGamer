package Informacion.Eventos;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.time.*;
import jakarta.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.BeanPropertyBindingResult;

class EventCommunityControllerTest {
@Test void mineUsesTheAuthenticatedAuthorAndCorrectView() {
 var community=mock(EventCommunityService.class); when(community.mine("player@test.cl")).thenReturn(List.of());
 var c=new EventCommunityController(community,mock(EventMediaService.class)); var model=new ExtendedModelMap();
 assertThat(c.mine(new UsernamePasswordAuthenticationToken("player@test.cl",null),model)).isEqualTo("Comunidad");
 verify(community).mine("player@test.cl"); assertThat(model.get("heading")).isEqualTo("Mis eventos");
}

@Test void formErrorsDoNotReachTheService() {
 var community=mock(EventCommunityService.class); var c=new EventCommunityController(community,mock(EventMediaService.class));
 var auth=new UsernamePasswordAuthenticationToken("player@test.cl",null);
 var errors=new BeanPropertyBindingResult(new Object(),"form"); errors.reject("invalid");
 var flash=new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap();
 assertThat(c.comment(1,new EventCommunityService.CommentForm(""),errors,auth,flash)).isEqualTo("redirect:/eventos/1/comunidad");
 assertThat(c.rate(1,new EventCommunityService.RatingForm(9),errors,auth,flash)).isEqualTo("redirect:/eventos/1/comunidad");
 assertThat(flash.getFlashAttributes()).containsKey("error");
 verifyNoInteractions(community);
}

@Test void validRatingReachesTheService() {
 var community=mock(EventCommunityService.class); var c=new EventCommunityController(community,mock(EventMediaService.class));
 var form=new EventCommunityService.RatingForm(5);
 c.rate(1,form,new BeanPropertyBindingResult(form,"form"),new UsernamePasswordAuthenticationToken("player@test.cl",null),
  new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap());
 verify(community).rate(1,"player@test.cl",form);
}

@Test void validCommentAndShareReachTheServiceAndConfirm() {
 var community=mock(EventCommunityService.class); var c=new EventCommunityController(community,mock(EventMediaService.class));
 var auth=new UsernamePasswordAuthenticationToken("player@test.cl",null); var form=new EventCommunityService.CommentForm("Buen torneo");
 var commented=new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap();
 assertThat(c.comment(1,form,new BeanPropertyBindingResult(form,"form"),auth,commented)).isEqualTo("redirect:/eventos/1/comunidad");
 var shared=new org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap();
 assertThat(c.share(1,auth,shared)).isEqualTo("redirect:/eventos/1/comunidad");
 verify(community).comment(1,"player@test.cl",form); verify(community).share(1,"player@test.cl");
 assertThat(commented.getFlashAttributes().containsKey("message")).isTrue();
 assertThat(shared.getFlashAttributes().containsKey("message")).isTrue();
}
}
