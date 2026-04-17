package com.groupeisi.company.service;

import com.groupeisi.company.dao.AchatsRepository;
import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dto.AchatsDTO;
import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.AchatsMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests AchatsService")
class AchatsServiceTest {

    @Mock
    private AchatsRepository achatsRepository;

    @Mock
    private ProduitsRepository produitsRepository;

    @Mock
    private AchatsMapper achatsMapper;

    @InjectMocks
    private AchatsService achatsService;

    private Produits produit;
    private Achats achat;
    private AchatsDTO achatDTO;

    @BeforeEach
    void setUp() {
        produit = Produits.builder()
                .id(1L).ref("PRD-001").name("iPhone 15").stock(50.0)
                .build();

        achat = Achats.builder()
                .id(1L).dateP(new Date()).quantity(10.0).product(produit)
                .build();

        achatDTO = AchatsDTO.builder()
                .id(1L).dateP(new Date()).quantity(10.0)
                .productId(1L).productName("iPhone 15").productRef("PRD-001")
                .build();
    }

    @Test
    @DisplayName("create - Doit créer un achat et augmenter le stock")
    void create_ShouldCreateAndIncreaseStock() {
        AchatsDTO newDTO = AchatsDTO.builder()
                .dateP(new Date()).quantity(20.0).productId(1L)
                .build();

        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(achatsMapper.toEntity(any(), any())).thenReturn(achat);
        when(achatsRepository.save(any())).thenReturn(achat);
        when(produitsRepository.save(any())).thenReturn(produit);
        when(achatsMapper.toDTO(any())).thenReturn(achatDTO);

        AchatsDTO result = achatsService.create(newDTO);

        assertThat(result).isNotNull();
        // Vérifier que le stock a augmenté
        assertThat(produit.getStock()).isEqualTo(70.0); // 50 + 20
        verify(produitsRepository).save(produit);
        verify(achatsRepository).save(any());
    }

    @Test
    @DisplayName("create - Doit échouer si produit n'existe pas")
    void create_WhenProductNotFound_ShouldThrowException() {
        AchatsDTO newDTO = AchatsDTO.builder()
                .dateP(new Date()).quantity(10.0).productId(999L)
                .build();

        when(produitsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> achatsService.create(newDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("delete - Doit supprimer et diminuer le stock")
    void delete_ShouldDeleteAndDecreaseStock() {
        when(achatsRepository.findById(1L)).thenReturn(Optional.of(achat));
        when(produitsRepository.save(any())).thenReturn(produit);

        achatsService.delete(1L);

        // Stock diminué car on annule l'achat
        assertThat(produit.getStock()).isEqualTo(40.0); // 50 - 10
        verify(achatsRepository).delete(achat);
        verify(produitsRepository).save(produit);
    }
}