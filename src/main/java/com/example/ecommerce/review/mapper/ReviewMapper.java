
package com.example.ecommerce.review.mapper;

import com.example.ecommerce.review.dto.ReviewDTO;
import com.example.ecommerce.review.entity.ReviewEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    ReviewDTO toDTO(ReviewEntity review);

    ReviewEntity toEntity(ReviewDTO dto);

    List<ReviewDTO> toDTOList(List<ReviewEntity> reviews);
}

