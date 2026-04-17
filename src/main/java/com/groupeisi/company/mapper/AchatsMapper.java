package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.AchatsDTO;
import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import org.springframework.stereotype.Component;

@Component
public class AchatsMapper {

    public AchatsDTO toDTO(Achats entity) {
        if (entity == null) return null;
        return AchatsDTO.builder()
                .id(entity.getId())
                .dateP(entity.getDateP())
                .quantity(entity.getQuantity())
                .productId(entity.getProduct().getId())
                .productName(entity.getProduct().getName())
                .productRef(entity.getProduct().getRef())
                .build();
    }

    public Achats toEntity(AchatsDTO dto, Produits product) {
        if (dto == null) return null;
        return Achats.builder()
                .id(dto.getId())
                .dateP(dto.getDateP())
                .quantity(dto.getQuantity())
                .product(product)
                .build();
    }
}