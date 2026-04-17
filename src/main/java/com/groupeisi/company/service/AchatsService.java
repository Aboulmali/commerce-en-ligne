package com.groupeisi.company.service;

import com.groupeisi.company.dao.AchatsRepository;
import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dto.AchatsDTO;
import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.AchatsMapper;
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
public class AchatsService {

    private final AchatsRepository achatsRepository;
    private final ProduitsRepository produitsRepository;
    private final AchatsMapper achatsMapper;

    @Transactional(readOnly = true)
    public List<AchatsDTO> findAll() {
        log.debug("📋 Récupération de tous les achats");
        return achatsRepository.findAllByOrderByDatePDesc().stream()
                .map(achatsMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AchatsDTO findById(Long id) {
        log.debug("🔍 Recherche achat id: {}", id);
        Achats achat = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achat", "id", id));
        return achatsMapper.toDTO(achat);
    }

    @Transactional(readOnly = true)
    public List<AchatsDTO> findByProduct(Long productId) {
        return achatsRepository.findByProductIdOrderByDatePDesc(productId).stream()
                .map(achatsMapper::toDTO)
                .collect(Collectors.toList());
    }

    public AchatsDTO create(AchatsDTO dto) {
        log.info("➕ Achat - Produit: {}, Quantité: {}", dto.getProductId(), dto.getQuantity());

        Produits product = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", dto.getProductId()));

        Achats achat = achatsMapper.toEntity(dto, product);
        Achats saved = achatsRepository.save(achat);

        // Stock AUGMENTE
        product.setStock(product.getStock() + dto.getQuantity());
        produitsRepository.save(product);

        log.info("✅ Achat créé. Stock {} → {}", product.getName(), product.getStock());
        return achatsMapper.toDTO(saved);
    }

    public AchatsDTO update(Long id, AchatsDTO dto) {
        log.info("✏️ Mise à jour achat id: {}", id);

        Achats existing = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achat", "id", id));

        Double oldQuantity = existing.getQuantity();
        Produits product = existing.getProduct();

        // Ajuster le stock
        product.setStock(product.getStock() - oldQuantity + dto.getQuantity());
        produitsRepository.save(product);

        existing.setDateP(dto.getDateP());
        existing.setQuantity(dto.getQuantity());

        if (dto.getProductId() != null && !dto.getProductId().equals(product.getId())) {
            Produits newProduct = produitsRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", dto.getProductId()));
            existing.setProduct(newProduct);
        }

        Achats updated = achatsRepository.save(existing);
        return achatsMapper.toDTO(updated);
    }

    public void delete(Long id) {
        log.info("🗑️ Suppression achat id: {}", id);

        Achats achat = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Achat", "id", id));

        // Rétablir le stock
        Produits product = achat.getProduct();
        product.setStock(product.getStock() - achat.getQuantity());
        produitsRepository.save(product);

        achatsRepository.delete(achat);
        log.info("✅ Achat supprimé. Stock ajusté: {}", product.getName());
    }

    @Transactional(readOnly = true)
    public long count() {
        return achatsRepository.count();
    }
}