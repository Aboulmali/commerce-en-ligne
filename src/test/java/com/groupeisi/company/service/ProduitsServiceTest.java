package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dto.ProduitsDTO;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.ProduitsMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests ProduitsService")
class ProduitsServiceTest {

    @Mock
    private ProduitsRepository produitsRepository;

    @Mock
    private ProduitsMapper produitsMapper;

    @InjectMocks
    private ProduitsService produitsService;

    private Produits produit;
    private ProduitsDTO produitDTO;

    @BeforeEach
    void setUp() {
        produit = Produits.builder()
                .id(1L)
                .ref("PRD-001")
                .name("iPhone 15")
                .stock(50.0)
                .build();

        produitDTO = ProduitsDTO.builder()
                .id(1L)
                .ref("PRD-001")
                .name("iPhone 15")
                .stock(50.0)
                .build();
    }

    @Test
    @DisplayName("findAll - Doit retourner la liste des produits")
    void findAll_ShouldReturnAllProducts() {
        Produits produit2 = Produits.builder().id(2L).ref("PRD-002").name("Samsung").stock(30.0).build();
        ProduitsDTO dto2 = ProduitsDTO.builder().id(2L).ref("PRD-002").name("Samsung").stock(30.0).build();

        when(produitsRepository.findAll()).thenReturn(Arrays.asList(produit, produit2));
        when(produitsMapper.toDTO(produit)).thenReturn(produitDTO);
        when(produitsMapper.toDTO(produit2)).thenReturn(dto2);

        List<ProduitsDTO> result = produitsService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("iPhone 15");
        assertThat(result.get(1).getName()).isEqualTo("Samsung");
        verify(produitsRepository).findAll();
    }

    @Test
    @DisplayName("findById - Doit retourner le produit quand il existe")
    void findById_WhenExists_ShouldReturnProduct() {
        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(produitsMapper.toDTO(produit)).thenReturn(produitDTO);

        ProduitsDTO result = produitsService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("iPhone 15");
    }

    @Test
    @DisplayName("findById - Doit lancer exception quand produit n'existe pas")
    void findById_WhenNotExists_ShouldThrowException() {
        when(produitsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produitsService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("create - Doit créer un produit avec succès")
    void create_ShouldCreateProduct() {
        ProduitsDTO newDTO = ProduitsDTO.builder().ref("PRD-003").name("MacBook").stock(20.0).build();
        Produits newEntity = Produits.builder().ref("PRD-003").name("MacBook").stock(20.0).build();
        Produits savedEntity = Produits.builder().id(3L).ref("PRD-003").name("MacBook").stock(20.0).build();
        ProduitsDTO savedDTO = ProduitsDTO.builder().id(3L).ref("PRD-003").name("MacBook").stock(20.0).build();

        when(produitsRepository.existsByRef("PRD-003")).thenReturn(false);
        when(produitsMapper.toEntity(newDTO)).thenReturn(newEntity);
        when(produitsRepository.save(newEntity)).thenReturn(savedEntity);
        when(produitsMapper.toDTO(savedEntity)).thenReturn(savedDTO);

        ProduitsDTO result = produitsService.create(newDTO);

        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getRef()).isEqualTo("PRD-003");
        assertThat(result.getName()).isEqualTo("MacBook");
        verify(produitsRepository).save(any(Produits.class));
    }

    @Test
    @DisplayName("create - Doit échouer si référence existe déjà")
    void create_WithDuplicateRef_ShouldThrowException() {
        ProduitsDTO duplicateDTO = ProduitsDTO.builder().ref("PRD-001").name("Test").stock(10.0).build();

        when(produitsRepository.existsByRef("PRD-001")).thenReturn(true);

        assertThatThrownBy(() -> produitsService.create(duplicateDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PRD-001");

        verify(produitsRepository, never()).save(any());
    }

    @Test
    @DisplayName("update - Doit mettre à jour le produit")
    void update_ShouldUpdateProduct() {
        ProduitsDTO updateDTO = ProduitsDTO.builder().ref("PRD-001").name("iPhone 15 Pro").stock(60.0).build();
        Produits updatedEntity = Produits.builder().id(1L).ref("PRD-001").name("iPhone 15 Pro").stock(60.0).build();
        ProduitsDTO updatedDTO = ProduitsDTO.builder().id(1L).ref("PRD-001").name("iPhone 15 Pro").stock(60.0).build();

        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(produitsRepository.save(any(Produits.class))).thenReturn(updatedEntity);
        when(produitsMapper.toDTO(updatedEntity)).thenReturn(updatedDTO);

        ProduitsDTO result = produitsService.update(1L, updateDTO);

        assertThat(result.getName()).isEqualTo("iPhone 15 Pro");
        assertThat(result.getStock()).isEqualTo(60.0);
    }

    @Test
    @DisplayName("delete - Doit supprimer le produit")
    void delete_ShouldDeleteProduct() {
        when(produitsRepository.findById(1L)).thenReturn(Optional.of(produit));
        doNothing().when(produitsRepository).delete(produit);

        produitsService.delete(1L);

        verify(produitsRepository).delete(produit);
    }

    @Test
    @DisplayName("delete - Doit échouer si produit n'existe pas")
    void delete_WhenNotExists_ShouldThrowException() {
        when(produitsRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> produitsService.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}