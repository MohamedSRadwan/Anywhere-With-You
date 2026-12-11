package com.sweetpotato.anywherewithyou.routing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sweetpotato.anywherewithyou.routing.model.Route;

public interface RouteRepository extends JpaRepository<Route, Long> {
}
