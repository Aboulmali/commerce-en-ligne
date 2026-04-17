package com.groupeisi.company.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentesDTO {

    private Long id;

    @NotNull(message = "La date est obligatoire")
    private Date dateP;

    @NotNull(message = "La quantité est obligatoire")
    @Min(value = 1, message = "La quantité doit être supérieure à 0")
    private Double quantity;

    @NotNull(message = "Le produit est obligatoire")
    private Long productId;

    // Champs en lecture seule
    private String productName;
    private String productRef;
    private Double productStock;
}