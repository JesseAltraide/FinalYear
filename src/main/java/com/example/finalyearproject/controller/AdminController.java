package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CreateCourse;
import com.example.finalyearproject.DTO.CreateDepartment;
import com.example.finalyearproject.DTO.CreateUser;
import com.example.finalyearproject.DTO.UserSummary;
import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Department;
import com.example.finalyearproject.service.AdminService;
import com.example.finalyearproject.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private AdminService adminService;

    @PostMapping("/course/create")
    public ResponseEntity<Course> createCourse(@RequestBody CreateCourse createCourse) {
        return courseService.createCourse(createCourse);
    }

    @PostMapping("/department/create")
    public ResponseEntity<Department> createDepartment(@RequestBody CreateDepartment createDepartment) {
        return adminService.createDepartment(createDepartment);
    }

    @PostMapping("/lecturer/{lecturerId}/assign-course/{courseCode}")
    public ResponseEntity<String> assignLecturer(@PathVariable String lecturerId, @PathVariable String courseCode) {
        return adminService.assignLecturerToCourse(lecturerId, courseCode);
    }

    @GetMapping("/users")
    public List<UserSummary> listUsers(@RequestParam(required = false) Roles role) {
        return adminService.listUsers(role);
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Integer userId) {
        return adminService.deleteUser(userId);
    }

    @PostMapping("/invite-admin")
    public ResponseEntity<UserSummary> inviteAdmin(@RequestBody CreateUser createUser) {
        return adminService.inviteAdmin(createUser);
    }
}
