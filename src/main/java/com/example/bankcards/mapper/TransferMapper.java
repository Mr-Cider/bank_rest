package com.example.bankcards.mapper;

import com.example.bankcards.dto.transfers.TransferResponseDto;
import com.example.bankcards.entity.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransferMapper {

    @Mapping(target = "fromCardMasked", source = "fromCard.number", qualifiedByName = "maskCardNumber")
    @Mapping(target = "toCardMasked", source = "toCard.number", qualifiedByName = "maskCardNumber")
    @Mapping(target = "status", source = "status")
    TransferResponseDto toResponseDto(Transfer transfer);

    @org.mapstruct.Named("maskCardNumber")
    default String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return null;
        }
        return "**** **** **** " + cardNumber.substring(12);
    }
}