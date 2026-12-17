package com.elroi.payment_services.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "Onboard_user")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OnboardUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @NotBlank
    @Email
    @Column(name = "email_address", unique = true)
    private String emailAddress;
    @NotBlank
    @Column(name = "password")
    private String password;
    @NotBlank
    @Column(name = "phone_number")
    private String phoneNumber;
    private Boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

}
