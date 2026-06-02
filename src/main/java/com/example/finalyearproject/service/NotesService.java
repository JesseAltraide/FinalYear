package com.example.finalyearproject.service;

import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Lecturer;
import com.example.finalyearproject.model.Notes;
import com.example.finalyearproject.repo.NotesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class NotesService {

    @Autowired
    NotesRepo notesRepo;

    @Autowired
    S3Service  s3Service;

    public void saveNotes(Course course, Integer week, MultipartFile file, String s3Key, Lecturer lecturer) {
        Notes note = new Notes();
        note.setCourse(course);
        note.setWeek(week);
        note.setTopic(file.getOriginalFilename());
        note.setS3Key(s3Key);
        note.setLecturer(lecturer);

        notesRepo.save(note);

    }

    private void validateNoteCourse(Notes note, String courseCode) {

        if (!note.getCourse()
                .getCourseCode()
                .equals(courseCode)) {

            throw new RuntimeException(
                    "Note does not belong to course"
            );
        }
    }

    public ResponseEntity<byte[]> downloadNotes(String courseCode, Integer noteId, Authentication authentication) throws IOException {
        Notes note = getNoteById(noteId);

        validateNoteCourse(note, courseCode);

        byte[] file = s3Service.downloadFile(note.getS3Key());

        //Try to understand this flow
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                note.getFileName() + "\""
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(file);
    }

    private Notes getNoteById(Integer noteId) {

        return notesRepo.findById(noteId).orElse(null);

    }

}
