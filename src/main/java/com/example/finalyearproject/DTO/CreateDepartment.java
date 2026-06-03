package com.example.finalyearproject.DTO;

import com.example.finalyearproject.Enum.Level;

public class CreateDepartment {

    private String departmentName;
    private Level maxLevel;

    public CreateDepartment() {
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Level getMaxLevel() {
        return maxLevel;
    }

    public void setMaxLevel(Level maxLevel) {
        this.maxLevel = maxLevel;
    }
}
