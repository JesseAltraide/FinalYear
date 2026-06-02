package com.example.finalyearproject.DTO;

import com.example.finalyearproject.model.Department;

import java.util.List;

public class CreateCourse {

    private String courseName;
    private String courseCode;
    private List<Department> department;

    public String getCourseName() {
        return courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public List<Department> getDepartment() {
        return department;
    }
}
