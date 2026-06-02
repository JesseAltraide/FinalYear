package com.example.finalyearproject.repo;

import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Student;
import com.example.finalyearproject.model.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentCourseRepo extends JpaRepository<StudentCourse, Integer> {

    List<StudentCourse> findByStudent(Student student);

    boolean existsByStudentAndCourse(Student student, Course course);
}
