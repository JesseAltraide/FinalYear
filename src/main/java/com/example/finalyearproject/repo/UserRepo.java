package com.example.finalyearproject.repo;

import com.example.finalyearproject.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer> {

    Optional <Users> findByEmail(String email);

}
