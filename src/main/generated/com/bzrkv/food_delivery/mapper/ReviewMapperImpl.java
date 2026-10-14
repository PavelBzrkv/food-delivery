package com.bzrkv.food_delivery.mapper;

import com.bzrkv.food_delivery.dto.response.ReviewResponseDTO;
import com.bzrkv.food_delivery.model.Review;
import com.bzrkv.food_delivery.model.User;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-01T20:03:32+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.1 (Oracle Corporation)"
)
@Component
public class ReviewMapperImpl implements ReviewMapper {

    @Override
    public ReviewResponseDTO toResponseDTO(Review review) {
        if ( review == null ) {
            return null;
        }

        ReviewResponseDTO reviewResponseDTO = new ReviewResponseDTO();

        reviewResponseDTO.setUsername( reviewUserUsername( review ) );
        reviewResponseDTO.setId( review.getId() );
        reviewResponseDTO.setRating( review.getRating() );
        reviewResponseDTO.setComment( review.getComment() );
        reviewResponseDTO.setCreatedAt( review.getCreatedAt() );

        return reviewResponseDTO;
    }

    @Override
    public List<ReviewResponseDTO> toResponseDTOList(List<Review> reviews) {
        if ( reviews == null ) {
            return null;
        }

        List<ReviewResponseDTO> list = new ArrayList<ReviewResponseDTO>( reviews.size() );
        for ( Review review : reviews ) {
            list.add( toResponseDTO( review ) );
        }

        return list;
    }

    private String reviewUserUsername(Review review) {
        User user = review.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getUsername();
    }
}
