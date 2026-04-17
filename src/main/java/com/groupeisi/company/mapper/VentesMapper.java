package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.VentesDTO;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.Ventes;
import org.springframework.stereotype.Component;

@Component
public class VentesMapper {

    public VentesDTO toDTO(Ventes entity) {
        if (entity == null) return null;
        return VentesDTO.builder()
                .id(entity.getId())
                .dateP(entity.getDateP())
                .quantity(entity.getQuantity())
                .productId(entity.getProduct().getId())
                .productName(entity.getProduct().getName())
                .productRef(entity.getProduct().getRef())
                .productStock(entity.getProduct().getStock())
                .build();
    }

    public Ventes toEntity(VentesDTO dto, Produits product) {
        if (dto == null) return null;
        return Ventes.builder()
                .id(dto.getId())
                .dateP(dto.getDateP())
                .quantity(dto.getQuantity())
                .product(product)
                .build();
    }
}