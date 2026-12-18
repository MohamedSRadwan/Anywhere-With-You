package com.sweetpotato.anywherewithyou.gesture.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;

@ExtendWith(MockitoExtension.class)
class AdminGestureControllerTest {
	private static final UUID MODERATOR_ID =
			UUID.fromString("0a1b2c3d-1111-2222-3333-444455556666");

	@Mock
	private GestureService gestureService;

	@InjectMocks
	private AdminGestureController controller;

	@Test
	void removesTheGestureOnBehalfOfTheModerator() {
		var auth = new UsernamePasswordAuthenticationToken(MODERATOR_ID.toString(),
				null, List.of(new SimpleGrantedAuthority("ROLE_MODERATOR")));

		var response = controller.remove(5L, auth);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
		verify(gestureService).remove(5L, MODERATOR_ID);
	}
}
