package com.booking.service_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booking.service_booking.model.Service;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface ServiceRepository extends JpaRepository<Service, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Service s WHERE s.id = :id")
    Optional<Service> findByIdWithLock(@Param("id") Integer id);

    List<Service> findByProvider_Email(String email);

    List<Service> findByActiveTrue();

    long countByActiveTrue();

    long countByActiveFalse();
}