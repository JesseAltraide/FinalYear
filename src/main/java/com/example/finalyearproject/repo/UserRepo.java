package com.example.finalyearproject.repo;

import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer> {

    Optional<Users> findByEmail(String email);

    long countByRole(Roles role);

    List<Users> findAllByRole(Roles role);
}
