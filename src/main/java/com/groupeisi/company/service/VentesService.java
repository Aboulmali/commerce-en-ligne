package com.groupeisi.company.service;

import com.groupeisi.company.dao.ProduitsRepository;
import com.groupeisi.company.dao.VentesRepository;
import com.groupeisi.company.dto.VentesDTO;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.Ventes;
import com.groupeisi.company.exception.InsufficientStockException;
import com.groupeisi.company.exception.ResourceNotFoundException;
import com.groupeisi.company.mapper.VentesMapper;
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
public class VentesService {

    private final VentesRepository ventesRepository;
    private final ProduitsRepository produitsRepository;
    private final VentesMapper ventesMapper;

    @Transactional(readOnly = true)
    public List<VentesDTO> findAll() {
        log.debug("📋 Récupération de toutes les ventes");
        return ventesRepository.findAllByOrderByDatePDesc().stream()
                .map(ventesMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VentesDTO findById(Long id) {
        Ventes vente = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente", "id", id));
        return ventesMapper.toDTO(vente);
    }

    @Transactional(readOnly = true)
    public List<VentesDTO> findByProduct(Long productId) {
        return ventesRepository.findByProductIdOrderByDatePDesc(productId).stream()
                .map(ventesMapper::toDTO)
                .collect(Collectors.toList());
    }

    public VentesDTO create(VentesDTO dto) {
        log.info("➕ Vente - Produit: {}, Quantité: {}", dto.getProductId(), dto.getQuantity());

        Produits product = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit", "id", dto.getProductId()));

        // Vérifier stock suffisant
        if (product.getStock() < dto.getQuantity()) {
            throw new InsufficientStockException(
                    product.getName(), product.getStock(), dto.getQuantity()
            );
        }

        Ventes vente = ventesMapper.toEntity(dto, product);
        Ventes saved = ventesRepository.save(vente);

        // Stock DIMINUE
        product.setStock(product.getStock() - dto.getQuantity());
        produitsRepository.save(product);

        log.info("✅ Vente créée. Stock {} → {}", product.getName(), product.getStock());
        return ventesMapper.toDTO(saved);
    }

    public VentesDTO update(Long id, VentesDTO dto) {
        log.info("✏️ Mise à jour vente id: {}", id);

        Ventes existing = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente", "id", id));

        Double oldQuantity = existing.getQuantity();
        Produits product = existing.getProduct();

        double newStock = product.getStock() + oldQuantity - dto.getQuantity();
        if (newStock < 0) {
            throw new InsufficientStockException(product.getName(), product.getStock() + oldQuantity, dto.getQuantity());
        }

        product.setStock(newStock);
        produitsRepository.save(product);

        existing.setDateP(dto.getDateP());
        existing.setQuantity(dto.getQuantity());

        Ventes updated = ventesRepository.save(existing);
        return ventesMapper.toDTO(updated);
    }

    public void delete(Long id) {
        log.info("🗑️ Suppression vente id: {}", id);

        Ventes vente = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vente", "id", id));

        // Rétablir le stock
        Produits product = vente.getProduct();
        product.setStock(product.getStock() + vente.getQuantity());
        produitsRepository.save(product);

        ventesRepository.delete(vente);
        log.info("✅ Vente supprimée. Stock ajusté: {}", product.getName());
    }

    @Transactional(readOnly = true)
    public long count() {
        return ventesRepository.count();
    }
}