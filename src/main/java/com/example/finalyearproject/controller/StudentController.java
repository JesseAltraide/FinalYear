package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CourseEnrollment;
import com.example.finalyearproject.DTO.CreateStudent;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.service.CourseService;
import com.example.finalyearproject.service.NotesService;
import com.example.finalyearproject.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private NotesService notesService;

    @PostMapping("/create")
    public ResponseEntity<String> createStudent(@RequestBody CreateStudent createstudent, Authentication authentication ) {
        return studentService.createstudent(createstudent, authentication);
        //Try to find out if I need to pass the Authentication
    }

    @PostMapping("/enroll")
    public ResponseEntity<String> courseEnrollment(@RequestBody CourseEnrollment courseEnrollment, Authentication authentication) {
        return courseService.courseEnrollment(courseEnrollment, authentication);
    }

    @GetMapping("/getAllCourses")
    public List<Course> getStudentCourses (Authentication authentication) {
        return courseService.getAllCourses(authentication);
    }

    @GetMapping("/get/{courseCode}")
    public ResponseEntity<?> getSpecificCourse(@PathVariable String courseCode, Authentication authentication) {

        Course course = courseService.getSpecificCourse(authentication, courseCode);
        return ResponseEntity.ok(course);
    }

    @GetMapping("/get/courses/{courseCode}/notes/{noteId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String courseCode, @PathVariable Integer noteId, Authentication authentication) throws IOException {
        return notesService.downloadNotes(courseCode, noteId, authentication);
    }

    //Upload for fyp
    @PostMapping("/upload/fyp")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,String courseCode, Authentication authentication) throws IOException {
        return studentService.uploadFypPapers(file, courseCode, authentication);
    }

    //Think about things to add

    //Move on to lecturer controller

}
