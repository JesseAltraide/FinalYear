package com.example.finalyearproject.DTO;

import com.example.finalyearproject.model.Department;
import jakarta.persistence.ManyToOne;

public class CreateLecturer {

    private String LecturerId;
    private Department department;

    public String getLecturerId() {
        return LecturerId;
    }

    public void setLecturerId(String lecturerId) {
        LecturerId = lecturerId;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
