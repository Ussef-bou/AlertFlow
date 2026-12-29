package com.alertflow.dashboardbff.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

/**
 * Converts a Postgres jsonb column to/from a plain Java String holding raw JSON text.
 * The dashboard-bff only ever reads classification_results.top_features, but a converter
 * must implement both directions to satisfy the AttributeConverter contract.
 */
@Converter
public class JsonbStringConverter implements AttributeConverter<String, Object> {

    @Override
    public Object convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            PGobject pgObject = new PGobject();
            pgObject.setType("jsonb");
            pgObject.setValue(attribute);
            return pgObject;
        } catch (SQLException e) {
            throw new IllegalArgumentException("Invalid JSON payload for jsonb column", e);
        }
    }

    @Override
    public String convertToEntityAttribute(Object dbData) {
        return dbData == null ? null : dbData.toString();
    }
}
