package com.booking.service_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.booking.service_booking.model.Provider;
import java.util.Optional;

public interface ProviderRepository extends JpaRepository<Provider, Integer> {

    Optional<Provider> findByEmail(String email);
}