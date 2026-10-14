package com.bzrkv.food_delivery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
        // Класс обертка
public class UserResponseDTO {

    private Long id;

    private String username;

     private String email;

}
