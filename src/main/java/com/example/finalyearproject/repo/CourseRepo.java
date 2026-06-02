package com.example.finalyearproject.repo;

import com.example.finalyearproject.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepo extends JpaRepository<Course, String> {

    Optional<Course> findByCourseCode(String courseCode);

    @Query("SELECT sc.course FROM StudentCourse sc where sc.student.matricNo = :studentMatricNo")
    Optional<List<Course>> findCoursesByStudentMatricNo(String studentMatricNo);
}
