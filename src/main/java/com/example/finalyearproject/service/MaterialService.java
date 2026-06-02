package com.example.finalyearproject.service;

import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Material;
import com.example.finalyearproject.model.Users;
import com.example.finalyearproject.repo.MaterialRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
public class MaterialService {

    @Autowired
    private MaterialRepo materialRepo;

    @Autowired
    private S3Service s3Service;

    public Material saveMaterial(MaterialType type,
                                 Course course,
                                 Users uploader,
                                 MultipartFile file,
                                 String s3Key,
                                 String topic,
                                 Integer week) {
        Material material = new Material();
        material.setType(type);
        material.setCourse(course);
        material.setUploader(uploader);
        material.setS3Key(s3Key);
        material.setFileName(file.getOriginalFilename());
        material.setTopic(topic);
        material.setWeek(week);
        material.setUploadedAt(LocalDateTime.now());
        return materialRepo.save(material);
    }

    public ResponseEntity<byte[]> downloadMaterial(String courseCode, Integer materialId) {
        Material material = materialRepo.findById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        if (!material.getCourse().getCourseCode().equals(courseCode)) {
            throw new RuntimeException("Material does not belong to this course");
        }

        byte[] file = s3Service.downloadFile(material.getS3Key());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + material.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }
}
