package com.sweetpotato.anywherewithyou.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import java.util.UUID;

import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import com.sweetpotato.anywherewithyou.user.service.FavoritePlacesService;

@ExtendWith(MockitoExtension.class)
class FavoritePlaceControllerTest {
    private static final UUID USER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");

    @Mock
    private FavoritePlacesService favoritePlacesService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private FavoritePlaceController controller;

    @BeforeEach
    void setUp() {
        when(authentication.getName()).thenReturn(USER_ID.toString());
    }

    @Test
    void getsFavoritePlacesForAuthenticatedUser() {
        List<FavoritePlaceDTO> places = List.of(
                new FavoritePlaceDTO("id", "Home", null, FavoritePlaceType.HOME));
        when(favoritePlacesService.getFavoritePlaces(USER_ID)).thenReturn(places);

        var response = controller.getFavoritePlaces(authentication);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(places);
        verify(favoritePlacesService).getFavoritePlaces(USER_ID);
    }

    @Test
    void addsFavoritePlaceForAuthenticatedUser() {
        FavoritePlaceDTO dto =
                new FavoritePlaceDTO(null, "Home", null, FavoritePlaceType.HOME);

        var response = controller.addFavoritePlace(authentication, dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlacesService).addFavoritePlace(USER_ID, dto);
    }

    @Test
    void deletesFavoritePlaceForAuthenticatedUser() {
        var response = controller.deleteFavoritePlace(authentication, "place-id");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlacesService).deleteFavoritePlace(USER_ID, "place-id");
    }

    @Test
    void updatesFavoritePlaceForAuthenticatedUser() {
        FavoritePlaceDTO dto =
                new FavoritePlaceDTO("place-id", "Work", null, FavoritePlaceType.WORK);

        var response = controller.updateFavoritePlace(authentication, dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlacesService).updateFavoritePlace(USER_ID, dto);
    }
}
