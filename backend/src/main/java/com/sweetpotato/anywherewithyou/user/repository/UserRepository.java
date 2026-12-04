package com.sweetpotato.anywherewithyou.user.repository;

import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.model.UserRole;
import com.sweetpotato.anywherewithyou.user.model.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    // find By id, find all (return list or page of users) already inherited from JpaRepository
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

//    long countUsers();
    long countByRoleAndStatus(UserRole role, UserStatus status);
    long countByRole(UserRole role);
    long countByStatus(UserStatus status);
}
