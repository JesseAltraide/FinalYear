package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateStudent;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Department;
import com.example.finalyearproject.model.Student;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.StudentRepo;
import com.example.finalyearproject.repo.UserRepo;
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
    UserService userService;

    @Autowired
    S3Service s3Service;

    @Autowired
    NotesService notesService;

    @Autowired
    CourseService courseService;

    public ResponseEntity<String> createstudent(CreateStudent createstudent, Authentication authentication) {

        Student student = new Student();
        Users user = new Users();
        student.setMatricNo(createstudent.getMatricNumber());
        student.setLevel(createstudent.getLevel());
        student.setDepartment(createstudent.getDepartment());
        user = userService.findUser(authentication);
        student.setUser(user);
        //Confirm this flow throws an error if the user email doesn't exist

        studentRepo.save(student);

        return new ResponseEntity<>("Student Created", HttpStatus.OK);

    }

    public Student getStudentByUserId(Users user){
        return studentRepo.findByUser(user).orElseThrow(() -> new RuntimeException("Student not found"));;
    }

    public ResponseEntity<String> uploadFypPapers(MultipartFile file, String courseCode, Authentication authentication) throws IOException {

        //Firstly, check if the user is allowed to upload
        Users user = userService.findUser(authentication);
        Student student = getStudentByUserId(user);
        Department department =student.getDepartment();
        Course course = courseService.getCourseById(courseCode);
        if (student.getLevel() != department.getMaxLevel()){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only final year students can upload");
        }

        String s3key = s3Service.uploadFile(file, courseCode, null);

        notesService.saveNotes(course, null, file, s3key, lecturer);

        return ResponseEntity.ok().body("success");
        //Fix this then make sure that we use the uploader type stuff, I'm tired
    }
}
