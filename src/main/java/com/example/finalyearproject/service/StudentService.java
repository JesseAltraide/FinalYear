package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateStudent;
import com.example.finalyearproject.DTO.MaterialSummary;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.exception.BadRequestException;
import com.example.finalyearproject.exception.ForbiddenException;
import com.example.finalyearproject.exception.NotFoundException;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Department;
import com.example.finalyearproject.model.Student;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.StudentCourseRepo;
import com.example.finalyearproject.repo.StudentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class StudentService {

    @Autowired
    StudentRepo studentRepo;

    @Autowired
    StudentCourseRepo studentCourseRepo;

    @Autowired
    UserService userService;

    @Autowired
    S3Service s3Service;

    @Autowired
    MaterialService materialService;

    @Autowired
    CourseService courseService;

    public ResponseEntity<String> createstudent(CreateStudent createstudent, Authentication authentication) {
        Student student = new Student();
        student.setMatricNo(createstudent.getMatricNumber());
        student.setLevel(createstudent.getLevel());
        student.setDepartment(createstudent.getDepartment());
        Users user = userService.findUser(authentication);
        student.setUser(user);

        studentRepo.save(student);

        return new ResponseEntity<>("Student Created", HttpStatus.OK);
    }

    public Student getStudentByUserId(Users user) {
        return studentRepo.findByUser(user).orElseThrow(() -> new NotFoundException("Student not found"));
    }

    public ResponseEntity<String> uploadFypPapers(MultipartFile file, String courseCode, String topic, Authentication authentication) throws IOException {
        Users user = userService.findUser(authentication);
        Student student = getStudentByUserId(user);
        Department department = student.getDepartment();
        Course course = courseService.getCourseById(courseCode);

        if (student.getLevel() != department.getMaxLevel()) {
            throw new ForbiddenException("Only final year students can upload FYP papers");
        }

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String s3key = s3Service.uploadFile(file, courseCode, MaterialType.FYP, null);
        materialService.saveMaterial(MaterialType.FYP, course, user, file, s3key, topic, null);

        return ResponseEntity.ok().body("success");
    }

    public List<MaterialSummary> listCourseMaterials(String courseCode, MaterialType typeFilter, Authentication authentication) {
        Users user = userService.findUser(authentication);
        Student student = getStudentByUserId(user);
        Course course = courseService.getCourseById(courseCode);

        boolean isEnrolled = studentCourseRepo.existsByStudentAndCourse(student, course);
        if (!isEnrolled) {
            throw new ForbiddenException("You are not enrolled in this course");
        }

        return materialService.listForCourse(courseCode, typeFilter);
    }
}
