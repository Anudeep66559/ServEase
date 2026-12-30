package com.booking.service_booking.repository;

import com.booking.service_booking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.booking.service_booking.model.Role;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}