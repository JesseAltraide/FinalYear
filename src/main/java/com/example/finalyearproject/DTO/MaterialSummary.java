package com.example.finalyearproject.DTO;

import com.example.finalyearproject.Enum.MaterialType;
import com.example.finalyearproject.model.Material;

import java.time.LocalDateTime;

public record MaterialSummary(
        Integer id,
        MaterialType type,
        String fileName,
        String topic,
        Integer week,
        LocalDateTime uploadedAt,
        String uploaderName
) {
    public static MaterialSummary from(Material m) {
        String name = m.getUploader() == null
                ? null
                : (m.getUploader().getFirstName() + " " + m.getUploader().getLastName());
        return new MaterialSummary(
                m.getId(),
                m.getType(),
                m.getFileName(),
                m.getTopic(),
                m.getWeek(),
                m.getUploadedAt(),
                name
        );
    }
}
