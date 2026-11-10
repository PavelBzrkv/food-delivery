package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.request.UserRequestDTO;
import com.bzrkv.food_delivery.dto.response.UserResponseDTO;
import com.bzrkv.food_delivery.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Из DTO запроса создаем сущность (роль проставится позже в сервисе)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    User toEntity(UserRequestDTO dto);

    // Из сохраненной сущности делаем DTO ответа для контроллера
    UserResponseDTO toResponseDTO(User user);
}
