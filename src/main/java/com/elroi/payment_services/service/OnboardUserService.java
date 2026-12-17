package com.elroi.payment_services.service;

import com.elroi.payment_services.dto.OnboardUserRequestDto;
import com.elroi.payment_services.dto.OnboardUserResponseDto;
import com.elroi.payment_services.entity.OnboardUser;
import com.elroi.payment_services.repository.OnboardUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service

public class OnboardUserService {
    private final OnboardUserRepository onboardUserRepository;

    public OnboardUserService(OnboardUserRepository onboardUserRepository) {

        this.onboardUserRepository = onboardUserRepository;
    }


    public OnboardUser onboardUser(OnboardUserRequestDto request) {
        if (request == null) {
            throw new RuntimeException("Request can not be empty");
        }
        log.info("OnboardUser {}", request.getEmailAddress());

        OnboardUser onboardUser = new OnboardUser();
        onboardUser.setEmailAddress(request.getEmailAddress());
        onboardUser.setPassword(request.getPassword());
        onboardUser.setPhoneNumber(request.getPhoneNumber());

        return onboardUserRepository.save(onboardUser);
    }

    public List<OnboardUserResponseDto> getUsers() {
        var users = onboardUserRepository.findAll();
        if (users.isEmpty()) {
            throw new RuntimeException("No users found");
        }
        return users.stream().map(user -> {
            OnboardUserResponseDto userDto = new OnboardUserResponseDto();
            userDto.setId(user.getId());
            userDto.setEmailAddress(user.getEmailAddress());
            userDto.setPhoneNumber(user.getPhoneNumber());
            userDto.setActive(user.getActive());
            userDto.setCreatedAt(user.getCreatedAt());
            userDto.setUpdatedAt(user.getUpdatedAt());
            return userDto;
        }).toList();
    }

}
