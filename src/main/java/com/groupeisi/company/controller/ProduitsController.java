package com.groupeisi.company.controller;

import com.groupeisi.company.dto.ProduitsDTO;
import com.groupeisi.company.service.ProduitsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProduitsController {

    private final ProduitsService produitsService;

    @GetMapping
    public ResponseEntity<List<ProduitsDTO>> getAll() {
        return ResponseEntity.ok(produitsService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProduitsDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(produitsService.findById(id));
    }

    @GetMapping("/ref/{ref}")
    public ResponseEntity<ProduitsDTO> getByRef(@PathVariable String ref) {
        return ResponseEntity.ok(produitsService.findByRef(ref));
    }

    @PostMapping
    public ResponseEntity<ProduitsDTO> create(@Valid @RequestBody ProduitsDTO dto) {
        ProduitsDTO created = produitsService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProduitsDTO> update(@PathVariable Long id,
                                              @Valid @RequestBody ProduitsDTO dto) {
        return ResponseEntity.ok(produitsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        produitsService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> count() {
        return ResponseEntity.ok(produitsService.count());
    }
}