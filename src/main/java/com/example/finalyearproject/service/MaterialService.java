package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.MaterialSummary;
import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.exception.BadRequestException;
import com.example.finalyearproject.exception.NotFoundException;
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
import java.util.List;

@Service
public class MaterialService {

    @Autowired
    private MaterialRepo materialRepo;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private CourseService courseService;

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
        Material material = getMaterialOrThrow(materialId);

        if (!material.getCourse().getCourseCode().equals(courseCode)) {
            throw new BadRequestException("Material does not belong to this course");
        }

        byte[] file = s3Service.downloadFile(material.getS3Key());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + material.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }

    public List<MaterialSummary> listForCourse(String courseCode, MaterialType typeFilter) {
        Course course = courseService.getCourseById(courseCode);
        List<Material> materials = typeFilter == null
                ? materialRepo.findByCourse(course)
                : materialRepo.findByCourseAndType(course, typeFilter);
        return materials.stream().map(MaterialSummary::from).toList();
    }

    public Material getMaterialOrThrow(Integer materialId) {
        return materialRepo.findById(materialId)
                .orElseThrow(() -> new NotFoundException("Material not found"));
    }

    public void deleteMaterial(Material material) {
        materialRepo.delete(material);
    }
}
