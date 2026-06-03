package com.example.finalyearproject.DTO;

import com.example.finalyearproject.model.Department;

import java.util.List;

public class CreateCourse {

    private String courseName;
    private String courseCode;
    private List<Department> department;

    public CreateCourse() {
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public List<Department> getDepartment() {
        return department;
    }

    public void setDepartment(List<Department> department) {
        this.department = department;
    }
}
