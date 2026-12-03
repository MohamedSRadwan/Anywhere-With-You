package com.sweetpotato.anywherewithyou.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.dto.FavoritePlaceDTO;
import com.sweetpotato.anywherewithyou.user.entity.FavoritePlace;
import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.FavoritePlaceType;
import com.sweetpotato.anywherewithyou.user.repository.FavoritePlaceRepository;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class FavoritePlacesServiceTest {
    private static final UUID USER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
    private static final String EMAIL = "user@example.com";
    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Mock
    private FavoritePlaceRepository favoritePlaceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FavoritePlacesService service;

    @Test
    void addsFavoritePlaceForTheAuthenticatedUserAndPersistsSpatialPoint() {
        User user = User.builder().id(USER_ID).email(EMAIL).build();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        FavoritePlaceDTO dto = new FavoritePlaceDTO(
                null, "Home", new Coordinate(12.5, 41.9), FavoritePlaceType.HOME);

        service.addFavoritePlace(USER_ID, dto);

        ArgumentCaptor<FavoritePlace> captor = ArgumentCaptor.forClass(FavoritePlace.class);
        verify(favoritePlaceRepository).save(captor.capture());
        FavoritePlace saved = captor.getValue();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getName()).isEqualTo("Home");
        assertThat(saved.getType()).isEqualTo(FavoritePlaceType.HOME);
        assertThat(saved.getLocation().getCoordinate().x).isEqualTo(12.5);
        assertThat(saved.getLocation().getCoordinate().y).isEqualTo(41.9);
        assertThat(saved.getLocation().getSRID()).isEqualTo(4326);
    }

    @Test
    void rejectsMissingNameOrTypeWhenAdding() {
        ResponseStatusException missingName = assertThrows(
                ResponseStatusException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new FavoritePlaceDTO(null, " ", new Coordinate(1, 2),
                                FavoritePlaceType.HOME)));
        ResponseStatusException missingType = assertThrows(
                ResponseStatusException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new FavoritePlaceDTO(null, "Home", new Coordinate(1, 2), null)));

        assertThat(missingName.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(missingType.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(userRepository, favoritePlaceRepository);
    }

    @Test
    void rejectsMissingOrNonFiniteLocationWhenAdding() {
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(User.builder().id(USER_ID).email(EMAIL).build()));

        ResponseStatusException missing = assertThrows(
                ResponseStatusException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new FavoritePlaceDTO(null, "Home", null, FavoritePlaceType.HOME)));
        ResponseStatusException nonFinite = assertThrows(
                ResponseStatusException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new FavoritePlaceDTO(null, "Home",
                                new Coordinate(Double.NaN, 2), FavoritePlaceType.HOME)));

        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(nonFinite.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(favoritePlaceRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void throwsWhenAddingForUnknownUser() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.addFavoritePlace(USER_ID,
                        new FavoritePlaceDTO(null, "Home", new Coordinate(1, 2),
                                FavoritePlaceType.HOME)));

        verifyNoInteractions(favoritePlaceRepository);
    }

    @Test
    void deletesOnlyTheFavoritePlaceOwnedByTheUser() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = FavoritePlace.builder().id(id).build();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));

        service.deleteFavoritePlace(USER_ID, id.toString());

        verify(favoritePlaceRepository).delete(favoritePlace);
    }

    @Test
    void rejectsMalformedDeleteIdsAndReportsMissingPlaces() {
        UUID id = UUID.randomUUID();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException malformed = assertThrows(
                ResponseStatusException.class,
                () -> service.deleteFavoritePlace(USER_ID, "not-a-uuid"));
        assertThat(malformed.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThrows(ResourceNotFoundException.class,
                () -> service.deleteFavoritePlace(USER_ID, id.toString()));
        verify(favoritePlaceRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void listsFavoritePlacesAsDtosWithCoordinates() {
        UUID id = UUID.randomUUID();
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(12.5, 41.9));
        FavoritePlace favoritePlace = FavoritePlace.builder()
                .id(id)
                .name("Home")
                .location(location)
                .type(FavoritePlaceType.HOME)
                .build();
        when(favoritePlaceRepository.findAllByUser_IdOrderByNameAsc(USER_ID))
                .thenReturn(List.of(favoritePlace));

        List<FavoritePlaceDTO> result = service.getFavoritePlaces(USER_ID);

        assertThat(result).singleElement().satisfies(dto -> {
            assertThat(dto.getId()).isEqualTo(id.toString());
            assertThat(dto.getName()).isEqualTo("Home");
            assertThat(dto.getLocation()).isEqualTo(new Coordinate(12.5, 41.9));
            assertThat(dto.getType()).isEqualTo(FavoritePlaceType.HOME);
        });
    }

    @Test
    void updatesOnlyProvidedFieldsForTheOwningUser() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = org.mockito.Mockito.mock(FavoritePlace.class);
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));
        FavoritePlaceDTO dto = new FavoritePlaceDTO(
                id.toString(), "Work", new Coordinate(10, 20), FavoritePlaceType.WORK);

        service.updateFavoritePlace(USER_ID, dto);

        verify(favoritePlace).setName("Work");
        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(favoritePlace).setLocation(pointCaptor.capture());
        assertThat(pointCaptor.getValue().getSRID()).isEqualTo(4326);
        verify(favoritePlace).setType(FavoritePlaceType.WORK);
    }

    @Test
    void skipsUnspecifiedFieldsDuringPatch() {
        UUID id = UUID.randomUUID();
        FavoritePlace favoritePlace = org.mockito.Mockito.mock(FavoritePlace.class);
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.of(favoritePlace));

        service.updateFavoritePlace(
                USER_ID, new FavoritePlaceDTO(id.toString(), null, null, null));

        verify(favoritePlace, never()).setName(org.mockito.ArgumentMatchers.any());
        verify(favoritePlace, never()).setLocation(org.mockito.ArgumentMatchers.any());
        verify(favoritePlace, never()).setType(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsPatchWithoutValidIdAndReportsUnknownPlace() {
        UUID id = UUID.randomUUID();
        when(favoritePlaceRepository.findByIdAndUser_Id(id, USER_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException missingId = assertThrows(
                ResponseStatusException.class,
                () -> service.updateFavoritePlace(
                        USER_ID, new FavoritePlaceDTO(null, "Home", null, null)));
        ResponseStatusException malformedId = assertThrows(
                ResponseStatusException.class,
                () -> service.updateFavoritePlace(
                        USER_ID, new FavoritePlaceDTO("bad-id", "Home", null, null)));

        assertThat(missingId.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(malformedId.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThrows(ResourceNotFoundException.class,
                () -> service.updateFavoritePlace(
                        USER_ID, new FavoritePlaceDTO(id.toString(), "Home", null, null)));
    }
}
