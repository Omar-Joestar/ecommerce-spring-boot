
package com.example.ecommerce.payment.mapper;

import com.example.ecommerce.payment.dto.PaymentDTO;
import com.example.ecommerce.payment.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "order.id")
    PaymentDTO toDTO(PaymentEntity payment);

    @Mapping(target = "order", ignore = true)
    PaymentEntity toEntity(PaymentDTO dto);

    List<PaymentDTO> toDTOList(List<PaymentEntity> payments);
}

