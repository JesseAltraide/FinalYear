package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CourseSummary;
import com.example.finalyearproject.DTO.CreateLecturer;
import com.example.finalyearproject.DTO.LecturerEnrollCourse;
import com.example.finalyearproject.DTO.MaterialSummary;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.service.LecturerService;
import com.example.finalyearproject.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/lecturer")
public class LecturerController {

    @Autowired
    private LecturerService lecturerService;

    @Autowired
    private MaterialService materialService;

    @PostMapping("/create")
    public ResponseEntity<Lecturer> createLecturer(@RequestBody CreateLecturer createLecturer, Authentication authentication) {
        return lecturerService.createLecturer(createLecturer, authentication);
    }

    @PostMapping("/enroll")
    public ResponseEntity<String> enrollLecturer(@RequestBody LecturerEnrollCourse lecturerEnrollCourse, Authentication authentication) {
        return lecturerService.enrollCourse(lecturerEnrollCourse, authentication);
    }

    @GetMapping("/courses")
    public List<CourseSummary> listMyCourses(Authentication authentication) {
        return lecturerService.listMyCourses(authentication);
    }

    @GetMapping("/courses/{courseCode}/materials")
    public List<MaterialSummary> listCourseMaterials(@PathVariable String courseCode,
                                                     @RequestParam(required = false) MaterialType type,
                                                     Authentication authentication) {
        return lecturerService.listCourseMaterials(courseCode, type, authentication);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadNotes(@RequestParam("file") MultipartFile file,
                                              @RequestParam String courseCode,
                                              @RequestParam Integer week,
                                              @RequestParam(required = false) String topic,
                                              Authentication authentication) throws IOException {
        return lecturerService.uploadNotes(file, courseCode, week, topic, authentication);
    }

    @PostMapping("/upload/past-question")
    public ResponseEntity<String> uploadPastQuestion(@RequestParam("file") MultipartFile file,
                                                     @RequestParam String courseCode,
                                                     @RequestParam(required = false) String topic,
                                                     Authentication authentication) throws IOException {
        return lecturerService.uploadPastQuestion(file, courseCode, topic, authentication);
    }

    @DeleteMapping("/materials/{materialId}")
    public ResponseEntity<String> deleteMaterial(@PathVariable Integer materialId, Authentication authentication) {
        return lecturerService.deleteMaterial(materialId, authentication);
    }

    @GetMapping("/get/courses/{courseCode}/materials/{materialId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String courseCode, @PathVariable Integer materialId) {
        return materialService.downloadMaterial(courseCode, materialId);
    }
}
