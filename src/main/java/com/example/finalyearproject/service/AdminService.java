package com.example.finalyearproject.service;

import com.example.finalyearproject.DTO.CreateDepartment;
import com.example.finalyearproject.DTO.CreateUser;
import com.example.finalyearproject.DTO.UserSummary;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.exception.BadRequestException;
import com.example.finalyearproject.exception.ConflictException;
import com.example.finalyearproject.exception.NotFoundException;
import com.example.finalyearproject.model.*;
import com.example.finalyearproject.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private DepartmentRepo departmentRepo;

    @Autowired
    private CourseRepo courseRepo;

    @Autowired
    private LecturerRepo lecturerRepo;

    @Autowired
    private StudentRepo studentRepo;

    @Autowired
    private StudentCourseRepo studentCourseRepo;

    @Autowired
    private MaterialRepo materialRepo;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public ResponseEntity<Department> createDepartment(CreateDepartment dto) {
        if (dto.getDepartmentName() == null || dto.getDepartmentName().isBlank()) {
            throw new BadRequestException("Department name is required");
        }
        Department department = new Department();
        department.setDepartmentName(dto.getDepartmentName());
        department.setMaxLevel(dto.getMaxLevel());
        return ResponseEntity.ok(departmentRepo.save(department));
    }

    @Transactional
    public ResponseEntity<String> assignLecturerToCourse(String lecturerId, String courseCode) {
        Lecturer lecturer = lecturerRepo.findById(lecturerId)
                .orElseThrow(() -> new NotFoundException("Lecturer not found"));
        Course course = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        boolean already = course.getLecturers().stream()
                .anyMatch(l -> l.getLecturerId().equals(lecturer.getLecturerId()));
        if (already) {
            throw new ConflictException("Lecturer is already assigned to this course");
        }

        course.getLecturers().add(lecturer);
        courseRepo.save(course);
        return ResponseEntity.ok("assigned");
    }

    public List<UserSummary> listUsers(Roles roleFilter) {
        List<Users> users = roleFilter == null
                ? userRepo.findAll()
                : userRepo.findAllByRole(roleFilter);
        return users.stream().map(UserSummary::from).toList();
    }

    @Transactional
    public ResponseEntity<String> deleteUser(Integer userId) {
        Users user = userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getRole() == Roles.ADMIN && userRepo.countByRole(Roles.ADMIN) <= 1) {
            throw new ConflictException("Cannot delete the only remaining admin");
        }

        // Orphan uploaded materials (keep them, drop the uploader link).
        List<Material> uploads = materialRepo.findByUploader(user);
        uploads.forEach(m -> m.setUploader(null));
        materialRepo.saveAll(uploads);

        // Clean up role-specific rows so the Users delete doesn't violate FKs.
        switch (user.getRole()) {
            case STUDENT -> {
                Optional<Student> student = studentRepo.findByUser(user);
                student.ifPresent(s -> {
                    studentCourseRepo.deleteAll(studentCourseRepo.findByStudent(s));
                    studentRepo.delete(s);
                });
            }
            case LECTURER -> {
                Optional<Lecturer> lecturer = lecturerRepo.findByUser(user);
                lecturer.ifPresent(l -> {
                    for (Course c : List.copyOf(l.getCourses())) {
                        c.getLecturers().removeIf(x -> x.getLecturerId().equals(l.getLecturerId()));
                        courseRepo.save(c);
                    }
                    lecturerRepo.delete(l);
                });
            }
            case ADMIN -> { /* nothing extra */ }
        }

        userRepo.delete(user);
        return ResponseEntity.ok("deleted");
    }

    public ResponseEntity<UserSummary> inviteAdmin(CreateUser dto) {
        if (dto.getEmail() == null || dto.getPassword() == null) {
            throw new BadRequestException("Email and password are required");
        }
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new ConflictException("A user with that email already exists");
        }

        Users admin = new Users();
        admin.setFirstName(dto.getFirstName());
        admin.setLastName(dto.getLastName());
        admin.setEmail(dto.getEmail());
        admin.setPassword(encoder.encode(dto.getPassword()));
        admin.setRole(Roles.ADMIN);
        admin.setCreatedAt(new Date(System.currentTimeMillis()));
        userRepo.save(admin);
        return ResponseEntity.ok(UserSummary.from(admin));
    }
}
