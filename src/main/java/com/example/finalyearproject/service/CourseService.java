package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CourseEnrollment;
import com.example.finalyearproject.DTO.CreateCourse;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.exception.ForbiddenException;
import com.example.finalyearproject.exception.NotFoundException;
import com.example.finalyearproject.model.*;
import com.example.finalyearproject.repo.CourseRepo;
import com.example.finalyearproject.repo.StudentCourseRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    @Autowired
    private CourseRepo courseRepo;

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentCourseRepo studentCourseRepo;

    @Autowired
    UserService userService;

    public ResponseEntity<Course> createCourse(CreateCourse createCourse) {

        Course course = new Course();
        course.setCourseName(createCourse.getCourseName());
        course.setCourseCode(createCourse.getCourseCode());
        course.setDepartment(createCourse.getDepartment());
        return new ResponseEntity<>(courseRepo.save(course), HttpStatus.CREATED);
    }

    public List<Course> getAllCourses(Authentication authentication) {
        Users user = userService.findUser(authentication);
        Student student = studentService.getStudentByUserId(user);
        return courseRepo.findCoursesByStudentMatricNo(student.getMatricNo());
    }

    public ResponseEntity<String> courseEnrollment(CourseEnrollment courseEnrollment, Authentication authentication) {
        Users user = userService.findUser(authentication);
        Student student = studentService.getStudentByUserId(user);
        Course course = courseRepo.findByCourseCode(courseEnrollment.getCourseCode())
                .orElseThrow(() -> new NotFoundException("Course not found"));

        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudent(student);
        studentCourse.setCourse(course);
        studentCourse.setSemester(courseEnrollment.getSemester());
        studentCourse.setSession(courseEnrollment.getSession());
        studentCourseRepo.save(studentCourse);
        return new ResponseEntity<>("Course Enrolled successfully", HttpStatus.OK);
    }

    public Course getSpecificCourse(Authentication authentication, String courseCode) {

        Users user = userService.findUser(authentication);

        Course course = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        if (user.getRole() == Roles.STUDENT) {
            Student student = studentService.getStudentByUserId(user);
            boolean isEnrolled = studentCourseRepo.existsByStudentAndCourse(student, course);
            if (!isEnrolled) {
                throw new ForbiddenException("You are not enrolled in this course");
            }
        }

        return course;
    }

    public Course getCourseById(String courseCode) {
        return courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found"));
    }
}
