package com.example.finalyearproject.DTO;

import com.example.finalyearproject.model.Course;
import com.example.finalyearproject.model.Department;

import java.util.List;

public record CourseSummary(
        String courseCode,
        String courseName,
        List<String> departments
) {
    public static CourseSummary from(Course c) {
        List<String> deptNames = c.getDepartment() == null
                ? List.of()
                : c.getDepartment().stream().map(Department::getDepartmentName).toList();
        return new CourseSummary(c.getCourseCode(), c.getCourseName(), deptNames);
    }
}
