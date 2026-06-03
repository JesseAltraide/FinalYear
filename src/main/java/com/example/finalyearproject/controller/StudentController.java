package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CourseEnrollment;
import com.example.finalyearproject.DTO.CreateStudent;
import com.example.finalyearproject.DTO.MaterialSummary;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.service.CourseService;
import com.example.finalyearproject.service.MaterialService;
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
    private MaterialService materialService;

    @PostMapping("/create")
    public ResponseEntity<String> createStudent(@RequestBody CreateStudent createstudent, Authentication authentication) {
        return studentService.createstudent(createstudent, authentication);
    }

    @PostMapping("/enroll")
    public ResponseEntity<String> courseEnrollment(@RequestBody CourseEnrollment courseEnrollment, Authentication authentication) {
        return courseService.courseEnrollment(courseEnrollment, authentication);
    }

    @GetMapping("/getAllCourses")
    public List<Course> getStudentCourses(Authentication authentication) {
        return courseService.getAllCourses(authentication);
    }

    @GetMapping("/get/{courseCode}")
    public ResponseEntity<?> getSpecificCourse(@PathVariable String courseCode, Authentication authentication) {
        Course course = courseService.getSpecificCourse(authentication, courseCode);
        return ResponseEntity.ok(course);
    }

    @GetMapping("/courses/{courseCode}/materials")
    public List<MaterialSummary> listCourseMaterials(@PathVariable String courseCode,
                                                     @RequestParam(required = false) MaterialType type,
                                                     Authentication authentication) {
        return studentService.listCourseMaterials(courseCode, type, authentication);
    }

    @GetMapping("/get/courses/{courseCode}/materials/{materialId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String courseCode, @PathVariable Integer materialId) {
        return materialService.downloadMaterial(courseCode, materialId);
    }

    @PostMapping("/upload/fyp")
    public ResponseEntity<String> uploadFypPaper(@RequestParam("file") MultipartFile file,
                                                 @RequestParam String courseCode,
                                                 @RequestParam(required = false) String topic,
                                                 Authentication authentication) throws IOException {
        return studentService.uploadFypPapers(file, courseCode, topic, authentication);
    }
}
