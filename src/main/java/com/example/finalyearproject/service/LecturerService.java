package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateLecturer;
import com.example.finalyearproject.DTO.LecturerEnrollCourse;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.LecturerRepo;
import com.example.finalyearproject.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class LecturerService {

    @Autowired
    LecturerRepo lecturerRepo;

    @Autowired
    UserService userService;

    @Autowired
    S3Service s3Service;

    @Autowired
    CourseService courseService;

    @Autowired
    NotesService notesService;

    public ResponseEntity<Lecturer> createLecturer(CreateLecturer createLecturer, Authentication authentication) {

        Lecturer lecturer = new Lecturer();
        lecturer.setLecturerId(createLecturer.getLecturerId());
        lecturer.setDepartment(createLecturer.getDepartment());
        Users user = userService.findUser(authentication);
        lecturer.setUser(user);
        return ResponseEntity.ok(lecturerRepo.save(lecturer));

    }

    private Lecturer getLecturerById(String lecturerId) {
        return lecturerRepo.findById(lecturerId).orElseThrow(() -> new RuntimeException("Lecturer not found"));
    }

    private Lecturer getLecturerByUserId(Users userId) {
        return lecturerRepo.findByUser(userId).orElseThrow(() -> new RuntimeException("Lecturer not found"));
    }

    public ResponseEntity<String> uploadFile(MultipartFile file, String courseCode, Integer week, Authentication authentication) throws IOException {
        Users user = userService.findUser(authentication);
        if (user.getRole() != Roles.LECTURER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Lecturer lecturer = getLecturerByUserId(user);

        if (file.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File is empty");
        }

        Course course = courseService.getCourseById(courseCode);

        if (course == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Course not found");
        }

        // 2. Check if lecturer is assigned to course
        boolean isAssigned = lecturer.getCourses()
                .stream()
                .anyMatch(c -> c.getCourseCode().equals(courseCode));

        if (!isAssigned) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not assigned to this course");
        }

        String s3key = s3Service.uploadFile(file, courseCode, week);

        notesService.saveNotes(course, week, file, s3key, lecturer);

        return ResponseEntity.ok().body("success");
    }

    public ResponseEntity<String> enrollCourse(LecturerEnrollCourse lecturerEnrollCourse, Authentication authentication) {
        Course course = courseService.getCourseById(lecturerEnrollCourse.getCourseCode());
        Users user =  userService.findUser(authentication);
        Lecturer lecturer = getLecturerByUserId(user);
        course.getLecturers().add(lecturer);

        return ResponseEntity.ok().body("success");


    }
}
