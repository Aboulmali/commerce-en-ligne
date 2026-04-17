package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dao.VentesRepository;
import com.groupeisi.company.dto.VentesDTO;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.Ventes;
import com.groupeisi.company.exception.InsufficientStockException;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.VentesMapper;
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
@DisplayName("Tests VentesService")
class VentesServiceTest {

    @Mock
    private VentesRepository ventesRepository;

    @Mock
    private ProduitsRepository produitsRepository;

    @Mock
    private VentesMapper ventesMapper;

    @InjectMocks
    private VentesService ventesService;

    private Produits produit;
    private Ventes vente;
    private VentesDTO venteDTO;

    @BeforeEach
    void setUp() {
        produit = Produits.builder()
                .id(1L).ref("PRD-001").name("iPhone 15").stock(50.0)
                .build();

        vente = Ventes.builder()
                .id(1L).dateP(new Date()).quantity(5.0).product(produit)
                .build();

        venteDTO = VentesDTO.builder()
                .id(1L).dateP(new Date()).quantity(5.0)
                .productId(1L).productName("iPhone 15").productRef("PRD-001")
                .build();
    }

    @Test
    @DisplayName("create - Doit créer une vente et diminuer le stock")
    void create_ShouldCreateAndDecreaseStock() {
        VentesDTO newDTO = VentesDTO.builder()
                .dateP(new Date()).quantity(10.0).productId(1L)
                .build();

        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(ventesMapper.toEntity(any(), any())).thenReturn(vente);
        when(ventesRepository.save(any())).thenReturn(vente);
        when(produitsRepository.save(any())).thenReturn(produit);
        when(ventesMapper.toDTO(any())).thenReturn(venteDTO);

        VentesDTO result = ventesService.create(newDTO);

        assertThat(result).isNotNull();
        // Vérifier que le stock a diminué
        assertThat(produit.getStock()).isEqualTo(40.0); // 50 - 10
        verify(produitsRepository).save(produit);
    }

    @Test
    @DisplayName("create - Doit échouer si stock insuffisant")
    void create_WhenInsufficientStock_ShouldThrowException() {
        VentesDTO newDTO = VentesDTO.builder()
                .dateP(new Date()).quantity(999.0).productId(1L) // Plus que le stock
                .build();

        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));

        assertThatThrownBy(() -> ventesService.create(newDTO))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Stock insuffisant")
                .hasMessageContaining("iPhone 15");

        verify(ventesRepository, never()).save(any());
        verify(produitsRepository, never()).save(any());
    }

    @Test
    @DisplayName("create - Doit échouer si produit n'existe pas")
    void create_WhenProductNotFound_ShouldThrowException() {
        VentesDTO newDTO = VentesDTO.builder()
                .dateP(new Date()).quantity(5.0).productId(999L)
                .build();

        when(produitsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventesService.create(newDTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("delete - Doit supprimer et augmenter le stock")
    void delete_ShouldDeleteAndIncreaseStock() {
        when(ventesRepository.findById(1L)).thenReturn(Optional.of(vente));
        when(produitsRepository.save(any())).thenReturn(produit);

        ventesService.delete(1L);

        // Stock augmenté car on annule la vente
        assertThat(produit.getStock()).isEqualTo(55.0); // 50 + 5
        verify(ventesRepository).delete(vente);
        verify(produitsRepository).save(produit);
    }

    @Test
    @DisplayName("create - Doit créer une vente avec exactement le stock disponible")
    void create_WithExactStock_ShouldSucceed() {
        VentesDTO newDTO = VentesDTO.builder()
                .dateP(new Date()).quantity(50.0).productId(1L) // Exactement le stock
                .build();

        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(ventesMapper.toEntity(any(), any())).thenReturn(vente);
        when(ventesRepository.save(any())).thenReturn(vente);
        when(produitsRepository.save(any())).thenReturn(produit);
        when(ventesMapper.toDTO(any())).thenReturn(venteDTO);

        VentesDTO result = ventesService.create(newDTO);

        assertThat(result).isNotNull();
        assertThat(produit.getStock()).isEqualTo(0.0); // 50 - 50
    }
}