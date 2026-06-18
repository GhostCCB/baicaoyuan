package com.baicaoyuan.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageDTOValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validatesPageCurrentAndSizeBounds() {
        PageDTO dto = new PageDTO();
        dto.setCurrent(0);
        dto.setSize(101);

        var violations = validator.validate(dto);

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(item ->
                item.getPropertyPath().toString().equals("current")
                        && item.getMessage().equals("页码必须大于等于1")));
        assertTrue(violations.stream().anyMatch(item ->
                item.getPropertyPath().toString().equals("size")
                        && item.getMessage().equals("每页数量不能超过100")));
    }
}
