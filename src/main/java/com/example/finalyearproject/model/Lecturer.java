package com.example.finalyearproject.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Lecturer {

    @Id
    private String lecturerId;
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    @OneToOne
    @JoinColumn(name = "user_id")
    private Users user;
    @ManyToMany(mappedBy = "lecturers")
    private List<Course> courses;
    @OneToMany(mappedBy = "lecturer")
    private List<Notes> notes;

    public Lecturer() {

    }

    public String getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(String lecturerId) {
        this.lecturerId = lecturerId;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }
}
