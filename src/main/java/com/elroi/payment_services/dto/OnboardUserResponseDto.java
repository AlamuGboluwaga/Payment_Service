package com.elroi.payment_services.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class OnboardUserResponseDto {

    private UUID id;
    private String emailAddress;
    private String phoneNumber;
    private Boolean active = true;
    private Instant createdAt;
    private Instant updatedAt;
}
