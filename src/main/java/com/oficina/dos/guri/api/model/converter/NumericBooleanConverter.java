package com.oficina.dos.guri.api.model.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.math.BigDecimal;

@Converter
public class NumericBooleanConverter implements AttributeConverter<Boolean, BigDecimal> {

    @Override
    public BigDecimal convertToDatabaseColumn(Boolean value) {
        if (value == null) {
            return null;
        }
        return value ? BigDecimal.ONE : BigDecimal.ZERO;
    }

    @Override
    public Boolean convertToEntityAttribute(BigDecimal value) {
        if (value == null) {
            return null;
        }
        if (BigDecimal.ZERO.compareTo(value) == 0) {
            return false;
        }
        if (BigDecimal.ONE.compareTo(value) == 0) {
            return true;
        }
        throw new IllegalArgumentException("Valor inválido para flg_finalizado: " + value);
    }
}
