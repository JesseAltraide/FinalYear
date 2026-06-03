package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CourseSummary;
import com.example.finalyearproject.DTO.CreateLecturer;
import com.example.finalyearproject.DTO.LecturerEnrollCourse;
import com.example.finalyearproject.DTO.MaterialSummary;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.exception.BadRequestException;
import com.example.finalyearproject.exception.ConflictException;
import com.example.finalyearproject.exception.ForbiddenException;
import com.example.finalyearproject.exception.NotFoundException;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.model.Material;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.CourseRepo;
import com.example.finalyearproject.repo.LecturerRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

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
        return lecturerRepo.findByUser(userId).orElseThrow(() -> new NotFoundException("Lecturer not found"));
    }

    @Transactional
    public ResponseEntity<String> uploadNotes(MultipartFile file, String courseCode, Integer week, String topic, Authentication authentication) throws IOException {
        return uploadAsLecturer(MaterialType.NOTE, week, file, courseCode, topic, authentication);
    }

    @Transactional
    public ResponseEntity<String> uploadPastQuestion(MultipartFile file, String courseCode, String topic, Authentication authentication) throws IOException {
        return uploadAsLecturer(MaterialType.PAST_QUESTION, null, file, courseCode, topic, authentication);
    }

    private ResponseEntity<String> uploadAsLecturer(MaterialType type, Integer week, MultipartFile file, String courseCode, String topic, Authentication authentication) throws IOException {
        Users user = userService.findUser(authentication);
        if (user.getRole() != Roles.LECTURER) {
            throw new ForbiddenException("Only lecturers can upload " + type.name().toLowerCase());
        }

        Lecturer lecturer = getLecturerByUserId(user);

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        Course course = courseService.getCourseById(courseCode);

        boolean isAssigned = lecturer.getCourses().stream()
                .anyMatch(c -> c.getCourseCode().equals(courseCode));
        if (!isAssigned) {
            throw new ForbiddenException("You are not assigned to this course");
        }

        String s3key = s3Service.uploadFile(file, courseCode, type, week);
        materialService.saveMaterial(type, course, user, file, s3key, topic, week);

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
            throw new ConflictException("Already enrolled in this course");
        }

        course.getLecturers().add(lecturer);
        courseRepo.save(course);

        return ResponseEntity.ok().body("success");
    }

    public List<CourseSummary> listMyCourses(Authentication authentication) {
        Users user = userService.findUser(authentication);
        Lecturer lecturer = getLecturerByUserId(user);
        return lecturer.getCourses().stream().map(CourseSummary::from).toList();
    }

    public List<MaterialSummary> listCourseMaterials(String courseCode, MaterialType typeFilter, Authentication authentication) {
        Users user = userService.findUser(authentication);
        Lecturer lecturer = getLecturerByUserId(user);

        boolean isAssigned = lecturer.getCourses().stream()
                .anyMatch(c -> c.getCourseCode().equals(courseCode));
        if (!isAssigned) {
            throw new ForbiddenException("You are not assigned to this course");
        }

        return materialService.listForCourse(courseCode, typeFilter);
    }

    @Transactional
    public ResponseEntity<String> deleteMaterial(Integer materialId, Authentication authentication) {
        Users user = userService.findUser(authentication);
        Lecturer lecturer = getLecturerByUserId(user);

        Material material = materialService.getMaterialOrThrow(materialId);

        boolean teachesCourse = lecturer.getCourses().stream()
                .anyMatch(c -> c.getCourseCode().equals(material.getCourse().getCourseCode()));
        if (!teachesCourse) {
            throw new ForbiddenException("You cannot delete materials for a course you do not teach");
        }

        materialService.deleteMaterial(material);
        return ResponseEntity.ok().body("deleted");
    }
}
