package com.elroi.payment_services.controller;

import com.elroi.payment_services.dto.OnboardUserRequestDto;
import com.elroi.payment_services.dto.OnboardUserResponseDto;
import com.elroi.payment_services.entity.OnboardUser;
import com.elroi.payment_services.service.OnboardUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OnboardUserController {
    private final OnboardUserService onboardUserService;

    public OnboardUserController(OnboardUserService onboardUserService) {
        this.onboardUserService = onboardUserService;
    }

    @PostMapping("/onboard/user")
    public ResponseEntity<OnboardUser> onboardUser(@Valid @RequestBody OnboardUserRequestDto request) {
        var newUser = onboardUserService.onboardUser(request);
        return ResponseEntity.ok(newUser);
    }

    @GetMapping("/onboard/user")
    public List<OnboardUserResponseDto> getUsers() {
        return onboardUserService.getUsers();
    }
}
