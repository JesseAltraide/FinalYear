package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CreateLecturer;
import com.example.finalyearproject.DTO.LecturerEnrollCourse;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.service.LecturerService;
import com.example.finalyearproject.service.NotesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/lecturer")
public class LecturerController {

    @Autowired
    private LecturerService lecturerService;

    @Autowired
    private NotesService notesService;

    //create Lecturer
    @PostMapping("/create")
    public ResponseEntity<Lecturer> createLecturer(@RequestBody CreateLecturer createLecturer, Authentication authentication) {
        return lecturerService.createLecturer(createLecturer, authentication);
    }

    //Enroll lecturer with a course
    @PostMapping("/enroll")
    public ResponseEntity<String> enrollLecturer(@RequestBody LecturerEnrollCourse lecturerEnrollCourse, Authentication authentication) {
        return lecturerService.enrollCourse(lecturerEnrollCourse,  authentication);
    }

    //Upload file
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile (@RequestParam("file")MultipartFile file, @RequestParam String courseCode, @RequestParam Integer week, Authentication authentication) throws IOException {
        return lecturerService.uploadFile(file, courseCode,week, authentication);
    }

    //Download file
    @GetMapping("/get/courses/{courseCode}/notes/{noteId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String courseCode, @PathVariable Integer noteId, Authentication authentication) throws IOException {
        return notesService.downloadNotes(courseCode, noteId, authentication);
    }

    //After this crosscheck the admin then start the frontend

}
