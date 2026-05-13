package com.scoolfy.api.registry.persistence.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Converter
public class ByteArrayBase64Converter implements AttributeConverter<byte[], String> {
    @Override
    public String convertToDatabaseColumn(final byte[] attribute) {
        return attribute == null ? null : Base64.getEncoder().encodeToString(attribute);
    }

    @Override
    public byte[] convertToEntityAttribute(final String dbData) {
        if (dbData == null) {
            return null;
        }
        try {
            return Base64.getDecoder().decode(dbData);
        } catch (IllegalArgumentException ex) {
            return dbData.getBytes(StandardCharsets.ISO_8859_1);
        }
    }
}
