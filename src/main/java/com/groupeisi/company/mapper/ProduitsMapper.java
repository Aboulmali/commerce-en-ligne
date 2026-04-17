package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.ProduitsDTO;
import com.groupeisi.company.entities.Produits;
import org.springframework.stereotype.Component;

@Component
public class ProduitsMapper {

    public ProduitsDTO toDTO(Produits entity) {
        if (entity == null) return null;
        return ProduitsDTO.builder()
                .id(entity.getId())
                .ref(entity.getRef())
                .name(entity.getName())
                .stock(entity.getStock())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public Produits toEntity(ProduitsDTO dto) {
        if (dto == null) return null;
        return Produits.builder()
                .id(dto.getId())
                .ref(dto.getRef())
                .name(dto.getName())
                .stock(dto.getStock())
                .build();
    }

    public void updateEntity(Produits entity, ProduitsDTO dto) {
        if (dto.getRef() != null) entity.setRef(dto.getRef());
        if (dto.getName() != null) entity.setName(dto.getName());
        if (dto.getStock() != null) entity.setStock(dto.getStock());
    }
}