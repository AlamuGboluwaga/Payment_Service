package com.elroi.payment_services.repository;

import com.elroi.payment_services.entity.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoginRepository extends JpaRepository<Login, UUID> {
    Optional<Login> findByEmailAndIsActive(String email, boolean active);
}
