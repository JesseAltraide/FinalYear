package com.example.finalyearproject.model;

import com.example.finalyearproject.Enum.Level;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Student {

    @Id
    @Column(unique = true)
    private String matricNo;
    @Enumerated(EnumType.STRING)
    private Level level;
    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    @OneToMany(mappedBy = "student")
    private List<StudentCourse> courses;
    @OneToOne
    @JoinColumn(name = "user_id")
    private Users user;

    public Student() {
    }

    public String getMatricNo() {
        return matricNo;
    }

    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<StudentCourse> getCourses() {
        return courses;
    }

    public void setCourses(List<StudentCourse> courses) {
        this.courses = courses;
    }

    public Users getUser() {
        return user;
    }

    public void setUser(Users user) {
        this.user = user;
    }
}
