package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dto.ProduitsDTO;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.ProduitsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProduitsService {

    private final ProduitsRepository produitsRepository;
    private final ProduitsMapper produitsMapper;

    // ===== READ ALL =====
    @Transactional(readOnly = true)
    public List<ProduitsDTO> findAll() {
        log.debug("📋 Récupération de tous les produits");
        return produitsRepository.findAll().stream()
                .map(produitsMapper::toDTO)
                .collect(Collectors.toList());
    }

    // ===== READ BY ID =====
    @Transactional(readOnly = true)
    public ProduitsDTO findById(Long id) {
        log.debug("🔍 Recherche produit id: {}", id);
        Produits produit = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", id));
        return produitsMapper.toDTO(produit);
    }

    // ===== READ BY REF =====
    @Transactional(readOnly = true)
    public ProduitsDTO findByRef(String ref) {
        log.debug("🔍 Recherche produit ref: {}", ref);
        Produits produit = produitsRepository.findByRef(ref)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "ref", ref));
        return produitsMapper.toDTO(produit);
    }

    // ===== CREATE =====
    public ProduitsDTO create(ProduitsDTO dto) {
        log.info("➕ Création produit: {} - {}", dto.getRef(), dto.getName());

        if (produitsRepository.existsByRef(dto.getRef())) {
            throw new RuntimeException("La référence '" + dto.getRef() + "' existe déjà");
        }

        Produits produit = produitsMapper.toEntity(dto);
        Produits saved = produitsRepository.save(produit);
        log.info("✅ Produit créé: {}", saved.getId());
        return produitsMapper.toDTO(saved);
    }

    // ===== UPDATE =====
    public ProduitsDTO update(Long id, ProduitsDTO dto) {
        log.info("✏️ Mise à jour produit id: {}", id);

        Produits existing = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", id));

        if (dto.getRef() != null && !dto.getRef().equals(existing.getRef())) {
            if (produitsRepository.existsByRefAndIdNot(dto.getRef(), id)) {
                throw new RuntimeException("La référence '" + dto.getRef() + "' existe déjà");
            }
        }

        produitsMapper.updateEntity(existing, dto);
        Produits updated = produitsRepository.save(existing);
        log.info("✅ Produit mis à jour: {}", id);
        return produitsMapper.toDTO(updated);
    }

    // ===== DELETE =====
    public void delete(Long id) {
        log.info("🗑️ Suppression produit id: {}", id);
        Produits produit = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", id));
        produitsRepository.delete(produit);
        log.info("✅ Produit supprimé: {}", id);
    }

    // ===== COUNT =====
    @Transactional(readOnly = true)
    public long count() {
        return produitsRepository.count();
    }
}