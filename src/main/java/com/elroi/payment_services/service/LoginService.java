package com.elroi.payment_services.service;

import com.elroi.payment_services.entity.Login;
import com.elroi.payment_services.repository.LoginRepository;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    final private LoginRepository loginRepository;

    public LoginService(LoginRepository loginRepository) {
        this.loginRepository = loginRepository;
    }

    public ResponseEntity<Login> createUser(@RequestBody Login request) {

        var newUser = new Login(request.getId(), request.getEmail(), request.getPassword(), request.isActive(), request.getLoginTime());

        return ResponseEntity.ok(loginRepository.save(newUser));
    }

    public ResponseEntity<Login> getUser(String email, boolean active) {

        Login user = loginRepository.findByEmailAndIsActive(email, active).orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(user);
    }

//    public void loadUser(Login login) {
//        getUser(login.getEmail(), login.isActive());
//    }
}

