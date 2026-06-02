package com.example.finalyearproject.model;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class PastQuestions {

    //Find a way to store and retrieve the file from the S3 bucket
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

}
