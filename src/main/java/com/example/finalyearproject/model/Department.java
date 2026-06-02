package com.example.finalyearproject.model;

import com.example.finalyearproject.Enum.Level;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Department {

    private String departmentName;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer departmentId;
    @Enumerated(EnumType.STRING)
    private Level maxLevel;

    @OneToMany(mappedBy = "department")
    private List<Student> student;

    @OneToMany(mappedBy = "department")
    private List<Lecturer> lecturer;

    @ManyToMany(mappedBy = "department")
    private List<Course> course;

    public Department() {

    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Level getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(Level maxLevel) {
        this.maxLevel = maxLevel;
    }

    public List<Lecturer> getLecturer() {
        return lecturer;
    }

    public void setLecturer(List<Lecturer> lecturer) {
        this.lecturer = lecturer;
    }

    public List<Student> getStudent() {
        return student;
    }

    public void setStudent(List<Student> student) {
        this.student = student;
    }

    public List<Course> getCourse() {
        return course;
    }

    public void setCourse(List<Course> course) {
        this.course = course;
    }
}
