package com.example.finalyearproject.repo;

import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LecturerRepo extends JpaRepository<Lecturer, String> {

    Optional<Lecturer> findById(String lecturerId);

    Optional<Lecturer> findByCourseCode(String courseCode);

    Optional<Lecturer> findByUser(Users user);
}
