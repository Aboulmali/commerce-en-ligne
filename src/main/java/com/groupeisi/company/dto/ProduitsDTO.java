package com.groupeisi.company.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProduitsDTO {

    private Long id;

    @NotBlank(message = "La référence est obligatoire")
    private String ref;

    @NotBlank(message = "Le nom est obligatoire")
    private String name;

    @NotNull(message = "Le stock est obligatoire")
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    private Double stock;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}