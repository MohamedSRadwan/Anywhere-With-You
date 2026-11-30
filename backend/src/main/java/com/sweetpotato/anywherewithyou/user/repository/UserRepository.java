package com.sweetpotato.anywherewithyou.user.repository;

import com.sweetpotato.anywherewithyou.user.entity.User;
import com.sweetpotato.anywherewithyou.user.enums.Role;
import com.sweetpotato.anywherewithyou.user.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    // find By id, find all (return list or page of users) already inherited from JpaRepository
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

//    long countUsers();
    long countByRoleAndStatus(Role role, Status status);
    long countByRole(Role role);
    long countByStatus(Status status);
}
