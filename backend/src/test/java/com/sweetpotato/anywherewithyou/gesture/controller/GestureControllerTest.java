package com.sweetpotato.anywherewithyou.gesture.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;

@ExtendWith(MockitoExtension.class)
class GestureControllerTest {
	private static final UUID USER_ID =
			UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");

	@Mock
	private GestureService gestureService;

	@InjectMocks
	private GestureController controller;

	@Test
	void uploadsOnBehalfOfTheAuthenticatedUser() {
		var file = new MockMultipartFile("file", "x.png", "image/png", new byte[] {1});
		var dto = new GestureDTO(1L, "https://signed", "image/png", 1);
		when(gestureService.upload(USER_ID, file)).thenReturn(dto);

		var response = controller.upload(auth(), file);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
		assertThat(response.getBody()).isSameAs(dto);
	}

	@Test
	void deletesAnUploadOnBehalfOfTheAuthenticatedUser() {
		var response = controller.delete(auth(), 5L);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
		verify(gestureService).deleteOwnUnattached(5L, USER_ID);
	}

	private static UsernamePasswordAuthenticationToken auth() {
		return new UsernamePasswordAuthenticationToken(USER_ID.toString(), null,
				List.of(new SimpleGrantedAuthority("ROLE_USER")));
	}
}
