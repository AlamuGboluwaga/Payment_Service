package com.elroi.payment_services.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OnboardUserRequestDto {
    @NotBlank
    @Email
    private String emailAddress;
    @NotBlank
    private String password;
    @NotBlank
    @Pattern(
            regexp = "^[0-9]{11}$",
            message = "Phone number must contain exactly 11 digits"
    )

    private String phoneNumber;
}
