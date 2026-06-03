package com.example.finalyearproject.repo;

import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Material;
import com.example.finalyearproject.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepo extends JpaRepository<Material, Integer> {

    List<Material> findByCourse(Course course);

    List<Material> findByCourseAndType(Course course, MaterialType type);

    List<Material> findByUploader(Users uploader);
}
