package com.example.finalyearproject.service;

import com.example.finalyearproject.model.MyUserDetails;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users user = userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));;
        if (user == null) {
            throw new UsernameNotFoundException(email);
        }
        return new MyUserDetails(user);
    }



}
