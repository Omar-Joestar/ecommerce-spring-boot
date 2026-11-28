
package com.example.ecommerce.order.mapper;

import com.example.ecommerce.order.dto.OrderDTO;
import com.example.ecommerce.order.dto.OrderItemDTO;
import com.example.ecommerce.order.entity.OrderEntity;
import com.example.ecommerce.order.entity.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "userId", source = "user.id")
    OrderDTO toDTO(OrderEntity order);

    @Mapping(target = "user", ignore = true)
    OrderEntity toEntity(OrderDTO dto);

    OrderItemDTO toDTO(OrderItemEntity item);

    @Mapping(target = "order", ignore = true)
    OrderItemEntity toEntity(OrderItemDTO dto);

    List<OrderItemDTO> toItemDTOList(List<OrderItemEntity> items);
}

