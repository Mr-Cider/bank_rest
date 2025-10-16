package com.example.bankcards.mapper;

import com.example.bankcards.dto.cards.CardDto;
import com.example.bankcards.dto.cards.NewCardDto;
import com.example.bankcards.dto.cards.UpdateCardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CardMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFirstName", source = "user.firstName")
    @Mapping(target = "userLastName", source = "user.lastName")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "maskedNumber", ignore = true)
    CardDto toCardDto(Card card);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "user", source = "userId", qualifiedByName = "userIdToUser")
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToStatus")
    @Mapping(target = "balance", source = "balance", defaultValue = "0")
    @Mapping(target = "outgoingTransfers", ignore = true)
    @Mapping(target = "incomingTransfers", ignore = true)
    Card toCard(NewCardDto newCardDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "number", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "outgoingTransfers", ignore = true)
    @Mapping(target = "incomingTransfers", ignore = true)
    @Mapping(target = "status", source = "status", qualifiedByName = "stringToStatus")
    void updateCardFromDto(UpdateCardDto updateCardDto, @MappingTarget Card card);

    @Named("userIdToUser")
    default User userIdToUser(Long userId) {
        if (userId == null) {
            return null;
        }
        User user = new User();
        user.setId(userId);
        return user;
    }

    @Named("stringToStatus")
    default Card.Status stringToStatus(String status) {
        if (status == null) {
            return Card.Status.ACTIVE;
        }
        try {
            return Card.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Card.Status.ACTIVE;
        }
    }
}