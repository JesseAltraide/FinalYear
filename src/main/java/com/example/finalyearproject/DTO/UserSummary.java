package com.example.finalyearproject.DTO;

import com.example.finalyearproject.Enum.Roles;
import com.example.finalyearproject.model.Users;

import java.util.Date;

public record UserSummary(
        Integer id,
        String firstName,
        String lastName,
        String email,
        Roles role,
        Date createdAt
) {
    public static UserSummary from(Users u) {
        return new UserSummary(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getRole(), u.getCreatedAt());
    }
}
