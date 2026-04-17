package com.groupeisi.company.controller;

import com.groupeisi.company.dto.AchatsDTO;
import com.groupeisi.company.service.AchatsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AchatsController {

    private final AchatsService achatsService;

    @GetMapping
    public ResponseEntity<List<AchatsDTO>> getAll() {
        return ResponseEntity.ok(achatsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AchatsDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(achatsService.findById(id));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<AchatsDTO>> getByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(achatsService.findByProduct(productId));
    }

    @PostMapping
    public ResponseEntity<AchatsDTO> create(@Valid @RequestBody AchatsDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(achatsService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AchatsDTO> update(@PathVariable Long id,
                                            @Valid @RequestBody AchatsDTO dto) {
        return ResponseEntity.ok(achatsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        achatsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}