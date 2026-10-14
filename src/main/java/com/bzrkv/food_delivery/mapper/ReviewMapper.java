package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.ReviewResponseDTO;
import com.bzrkv.food_delivery.model.Review;
import jakarta.xml.bind.annotation.XmlSchemaTypes;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "username", source = "user.username")
    ReviewResponseDTO toResponseDTO(Review review);

    List<ReviewResponseDTO> toResponseDTOList(List<Review> reviews);
}
