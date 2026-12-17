package com.elroi.payment_services.controller;

import com.elroi.payment_services.entity.Login;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
    @PostMapping("create/user")
    public ResponseEntity<Login> createUser(@RequestBody Login request) {

        return null;
    }
}
