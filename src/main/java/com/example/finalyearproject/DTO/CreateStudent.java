package com.example.finalyearproject.DTO;

import com.example.finalyearproject.Enum.Level;
import com.example.finalyearproject.model.Department;

public class CreateStudent {
    private String matricNumber;
    private Level level;
    private Department department;

    public String getMatricNumber() {
        return matricNumber;
    }

    public void setMatricNumber(String matricNumber) {
        this.matricNumber = matricNumber;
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
}
