package com.elroi.payment_services.repository;

import com.elroi.payment_services.entity.OnboardUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OnboardUserRepository extends JpaRepository<OnboardUser, UUID> {

}
