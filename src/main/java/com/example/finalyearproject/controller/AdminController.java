package com.example.finalyearproject.controller;

import com.example.finalyearproject.DTO.CreateCourse;
import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CourseService courseService;

    //Create admin

    @PostMapping("/create")
    public ResponseEntity<Course> createCourse (@RequestBody CreateCourse createCourse) {
        //When do you use authentication or rather when do you pass it
        return courseService.createCourse(createCourse);

    }

    //Remove Student

    //Remove Lecturer

    //Edit course

    //Assign Lecturers to courses, is this a lecturers job or a HOD's job

}
