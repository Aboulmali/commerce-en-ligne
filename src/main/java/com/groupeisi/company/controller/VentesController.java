package com.groupeisi.company.controller;

import com.groupeisi.company.dto.VentesDTO;
import com.groupeisi.company.service.VentesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VentesController {

    private final VentesService ventesService;

    @GetMapping
    public ResponseEntity<List<VentesDTO>> getAll() {
        return ResponseEntity.ok(ventesService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentesDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ventesService.findById(id));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<VentesDTO>> getByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(ventesService.findByProduct(productId));
    }

    @PostMapping
    public ResponseEntity<VentesDTO> create(@Valid @RequestBody VentesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventesService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VentesDTO> update(@PathVariable Long id,
                                            @Valid @RequestBody VentesDTO dto) {
        return ResponseEntity.ok(ventesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ventesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}