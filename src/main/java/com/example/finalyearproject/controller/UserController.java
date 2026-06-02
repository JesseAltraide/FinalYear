package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CreateUser;
import com.example.finalyearproject.DTO.LoginUser;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String createUser(@RequestBody CreateUser createUser) {
        return userService.createUser(createUser);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody LoginUser loginUser) {
        return userService.loginuser(loginUser);
    }

}
