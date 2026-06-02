package com.example.finalyearproject.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
public class Course {

    private String courseName;
    @Id
    private String courseCode;
    @ManyToMany
    @JoinTable(
            name = "course_department",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "department_id")
    )
    private List<Department> department;

    @OneToMany(mappedBy = "course")
    private List<StudentCourse> students;

    @ManyToMany
    @JoinTable(
            name = "course_lecturer",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "lecturer_id")
    )
    private List<Lecturer> lecturers;

    @OneToMany(mappedBy = "course")
    private List<Notes> notes;

    @OneToMany(mappedBy = "course")
    private List<PastQuestions> pastQuestions;

    public Course() {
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

    public List<StudentCourse> getStudents() {
        return students;
    }

    public void setStudents(List<StudentCourse> students) {
        this.students = students;
    }

    public List<Lecturer> getLecturers() {
        return lecturers;
    }

    public void setLecturers(List<Lecturer> lecturers) {
        this.lecturers = lecturers;
    }

    public List<Notes> getNotes() {
        return notes;
    }

    public void setNotes(List<Notes> notes) {
        this.notes = notes;
    }

    public List<PastQuestions> getPastQuestions() {
        return pastQuestions;
    }

    public void setPastQuestions(List<PastQuestions> pastQuestions) {
        this.pastQuestions = pastQuestions;
    }
}
