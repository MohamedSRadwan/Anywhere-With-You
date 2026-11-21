package com.AnywhereWithYou.Backend.Repository;

import com.AnywhereWithYou.Backend.DTO.UserDTO;
import com.AnywhereWithYou.Backend.Entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // find By id, find all (return list or page of users) already inherited from JpaRepository

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // force it to return user dto
    Page<UserDTO> findAllBy(Pageable pageable);

    Page<UserDTO> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

}