package com.bzrkv.food_delivery.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DishRequestDTO {

    @NotBlank(message = "Название блюда не может быть пустым")
    private String name;

    private String description;

    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть больше нуля")
    @NotNull(message = "Цена обязательна для заполнения")
    private BigDecimal price;

    private String imageUrl;

    private Long categoryId; // Клиент просто присылает ID категории

}
