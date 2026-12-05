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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.locationtech.jts.geom.Coordinate;

import java.util.UUID;

import com.sweetpotato.anywherewithyou.user.dto.CreateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.dto.UpdateFavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import com.sweetpotato.anywherewithyou.user.service.FavoritePlaceService;

@ExtendWith(MockitoExtension.class)
class FavoritePlaceControllerTest {
    private static final UUID USER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
    private static final UUID PLACE_ID =
            UUID.fromString("77db9760-4fb9-4dfb-9a7f-d8eb5df6babc");

    @Mock
    private FavoritePlaceService favoritePlaceService;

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
        var pageable = PageRequest.of(0, 10);
        Page<FavoritePlaceDTO> places = new PageImpl<>(List.of(
                new FavoritePlaceDTO("id", "Home", null, FavoritePlaceType.HOME)), pageable, 1);
        when(favoritePlaceService.getFavoritePlaces(USER_ID, pageable)).thenReturn(places);

        var response = controller.getFavoritePlaces(authentication, pageable);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(places);
        verify(favoritePlaceService).getFavoritePlaces(USER_ID, pageable);
    }

    @Test
    void addsFavoritePlaceForAuthenticatedUser() {
        CreateFavoritePlaceDTO dto = new CreateFavoritePlaceDTO(
                "Home", new Coordinate(12.5, 41.9), FavoritePlaceType.HOME);

        var response = controller.addFavoritePlace(authentication, dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlaceService).addFavoritePlace(USER_ID, dto);
    }

    @Test
    void deletesFavoritePlaceForAuthenticatedUser() {
        var response = controller.deleteFavoritePlace(authentication, PLACE_ID);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlaceService).deleteFavoritePlace(USER_ID, PLACE_ID);
    }

    @Test
    void updatesFavoritePlaceForAuthenticatedUser() {
        UpdateFavoritePlaceDTO dto =
                new UpdateFavoritePlaceDTO(PLACE_ID, "Work", null, FavoritePlaceType.WORK);

        var response = controller.updateFavoritePlace(authentication, dto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(favoritePlaceService).updateFavoritePlace(USER_ID, dto);
    }
}
