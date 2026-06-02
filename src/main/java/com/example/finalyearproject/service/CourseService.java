package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CourseEnrollment;
import com.example.finalyearproject.DTO.CreateCourse;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.*;
import com.example.finalyearproject.repo.CourseRepo;
import com.example.finalyearproject.repo.StudentCourseRepo;
import com.example.finalyearproject.repo.StudentRepo;
import com.example.finalyearproject.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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
        //Should level be added?
        //What about carryover students?
        course.setDepartment(createCourse.getDepartment());
        return new ResponseEntity<>(courseRepo.save(course),  HttpStatus.CREATED);

    }

    public List<Course> getAllCourses(Authentication authentication) {
        String userEmail = authentication.getName();
        Users user = userService.findUser(authentication);
        Student student = studentService.getStudentByUserId(user);
        List<Course> courses = courseRepo.findCoursesByStudentMatricNo(student.getMatricNo()).orElseThrow(() -> new RuntimeException("Course not found"));;
        return courses;


    }

    public ResponseEntity<String> courseEnrollment(CourseEnrollment courseEnrollment, Authentication authentication) {
        String userEmail = authentication.getName();
        Users user = userService.findUser(authentication);
        Student student = studentService.getStudentByUserId(user);
        Course course = courseRepo.findByCourseCode(courseEnrollment.getCourseCode()).orElseThrow(() -> new RuntimeException("Course not found"));
        StudentCourse studentCourse = new StudentCourse();
        studentCourse.setStudent(student);
        studentCourse.setCourse(course);
        studentCourse.setSemester(courseEnrollment.getSemester());
        studentCourse.setSession(courseEnrollment.getSession());
        studentCourseRepo.save(studentCourse);
        return new ResponseEntity<>("Course Enrolled successfully",HttpStatus.OK);
        //There also has to be a check if the course is actually being offered by the student's department
        //Remember that the user isn't creating the course, they are just selecting an existing  course
        //To create course, who does that, I think it should be the admin
        //Thinking about more admin jobs
        //Remember that there are general courses
        //General should be part of department

    }

    public Course getSpecificCourse(Authentication authentication, String courseCode) {

        Users user = userService.findUser(authentication);

        Course course = courseRepo.findByCourseCode(courseCode).orElseThrow(() -> new RuntimeException("Course not found"));

        if (user.getRole() == Roles.STUDENT) {

            Student student = studentService.getStudentByUserId(user);

            boolean isEnrolled = studentCourseRepo
                    .existsByStudentAndCourse(student, course);

            if (!isEnrolled) {
                throw new RuntimeException("You are not enrolled in this course");
            }
        }

        // lecturers/admins can access freely (or restrict later)

        return course;
    }

    public Course getCourseById(String courseCode) {
        return courseRepo.findByCourseCode(courseCode).orElseThrow(() -> new RuntimeException("Course not found"));
    }
}
