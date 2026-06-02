package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateLecturer;
import com.example.finalyearproject.DTO.LecturerEnrollCourse;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.CourseRepo;
import com.example.finalyearproject.repo.LecturerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class LecturerService {

    @Autowired
    LecturerRepo lecturerRepo;

    @Autowired
    CourseRepo courseRepo;

    @Autowired
    UserService userService;

    @Autowired
    S3Service s3Service;

    @Autowired
    CourseService courseService;

    @Autowired
    MaterialService materialService;

    public ResponseEntity<Lecturer> createLecturer(CreateLecturer createLecturer, Authentication authentication) {

        Lecturer lecturer = new Lecturer();
        lecturer.setLecturerId(createLecturer.getLecturerId());
        lecturer.setDepartment(createLecturer.getDepartment());
        Users user = userService.findUser(authentication);
        lecturer.setUser(user);
        return ResponseEntity.ok(lecturerRepo.save(lecturer));
    }

    private Lecturer getLecturerByUserId(Users userId) {
        return lecturerRepo.findByUser(userId).orElseThrow(() -> new RuntimeException("Lecturer not found"));
    }

    @Transactional
    public ResponseEntity<String> uploadFile(MultipartFile file, String courseCode, Integer week, String topic, Authentication authentication) throws IOException {
        Users user = userService.findUser(authentication);
        if (user.getRole() != Roles.LECTURER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Lecturer lecturer = getLecturerByUserId(user);

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File is empty");
        }

        Course course = courseService.getCourseById(courseCode);

        boolean isAssigned = lecturer.getCourses()
                .stream()
                .anyMatch(c -> c.getCourseCode().equals(courseCode));

        if (!isAssigned) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not assigned to this course");
        }

        String s3key = s3Service.uploadFile(file, courseCode, MaterialType.NOTE, week);

        materialService.saveMaterial(MaterialType.NOTE, course, user, file, s3key, topic, week);

        return ResponseEntity.ok().body("success");
    }

    @Transactional
    public ResponseEntity<String> enrollCourse(LecturerEnrollCourse lecturerEnrollCourse, Authentication authentication) {
        Course course = courseService.getCourseById(lecturerEnrollCourse.getCourseCode());
        Users user = userService.findUser(authentication);
        Lecturer lecturer = getLecturerByUserId(user);

        boolean alreadyEnrolled = course.getLecturers().stream()
                .anyMatch(l -> l.getLecturerId().equals(lecturer.getLecturerId()));
        if (alreadyEnrolled) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Already enrolled in this course");
        }

        course.getLecturers().add(lecturer);
        courseRepo.save(course);

        return ResponseEntity.ok().body("success");
    }
}
