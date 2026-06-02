package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateUser;
import com.example.finalyearproject.DTO.LoginUser;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserService {

    @Autowired
    UserRepo  userRepo;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtService jwtService;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public String createUser(CreateUser createUser) {

        Users user = new Users();
        user.setFirstName(createUser.getFirstName());
        user.setLastName(createUser.getLastName());
        user.setEmail(createUser.getEmail());
        user.setPassword(encoder.encode(createUser.getPassword()));
        user.setCreatedAt(new Date(System.currentTimeMillis()));
        user.setRole(createUser.getRole());
        userRepo.save(user);

        return "User Created";
    }

    public ResponseEntity<String> loginuser(LoginUser loginUser) {

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUser.getEmail(), loginUser.getPassword()));

        if (authentication.isAuthenticated()) {

            String role = authentication.getAuthorities().stream()
                    .findFirst().map(GrantedAuthority::getAuthority).orElse("ROLE_CANDIDATE");


            return new ResponseEntity<>(jwtService.generateToken(loginUser.getEmail(), role),  HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

    }

    public Users findUser (Authentication authentication) {
        String userEmail = authentication.getName();
        return userRepo.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));
    }

    //Create a function where the user fills the required field for their roles and then it's stored in their respective tables
}
