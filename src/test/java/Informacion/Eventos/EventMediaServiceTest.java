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

class EventMediaServiceTest {
@Test void invalidFileCannotBeStored() {
 var db=mock(EventMediaRepository.class); var ownership=mock(EventOwnershipService.class);
 var service=new EventMediaService(db,ownership);
 var file=new MockMultipartFile("file","payload.html","text/html","<script>".getBytes());
 assertThatThrownBy(()->service.upload(1,"owner@test.cl",file,"demo")).isInstanceOf(ResponseStatusException.class);
 verify(ownership).requireOwner(1,"owner@test.cl"); verifyNoInteractions(db);
}

@Test void mp4HeaderIsValidatedBeforeStoring() {
 var db=mock(EventMediaRepository.class); var service=new EventMediaService(db,mock(EventOwnershipService.class));
 for(var bad:List.of(new byte[8],mp4(8,"ftyp"),mp4(64,"ftyp"),mp4(16,"nope"))) rejects(service,"video/mp4",bad);
 verifyNoInteractions(db);
 service.upload(1,"owner@test.cl",new MockMultipartFile("file","v.mp4","video/mp4",mp4(16,"ftyp")),"demo");
 verify(db).saveAndFlush(argThat(item->"VIDEO".equals(item.kind)));
}

@Test void imageMustMatchItsDeclaredTypeAndPixelLimit() throws Exception {
 var db=mock(EventMediaRepository.class); var service=new EventMediaService(db,mock(EventOwnershipService.class));
 rejects(service,"image/jpeg",image("png",1,1));
 rejects(service,"image/png",image("jpeg",1,1));
 rejects(service,"image/png",image("png",3200,3200));
 verifyNoInteractions(db);
 service.upload(1,"owner@test.cl",new MockMultipartFile("file","p.jpg","image/jpeg",image("jpeg",1,1)),"demo");
 verify(db).saveAndFlush(argThat(item->"PHOTO".equals(item.kind)));
}

private static void rejects(EventMediaService service,String type,byte[] content) {
 var file=new MockMultipartFile("file","f",type,content);
 assertThatThrownBy(()->service.upload(1,"owner@test.cl",file,"demo")).isInstanceOf(ResponseStatusException.class);
}

private static byte[] mp4(int boxSize,String boxType) {
 return java.nio.ByteBuffer.allocate(16).putInt(boxSize).put(boxType.getBytes()).array();
}

private static byte[] image(String format,int width,int height) throws java.io.IOException {
 var out=new java.io.ByteArrayOutputStream();
 javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(width,height,java.awt.image.BufferedImage.TYPE_BYTE_GRAY),format,out);
 return out.toByteArray();
}
}
