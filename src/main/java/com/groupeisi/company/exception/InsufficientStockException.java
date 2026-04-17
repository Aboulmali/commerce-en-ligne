package com.groupeisi.company.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String productName, double available, double requested) {
        super(String.format(
                "Stock insuffisant pour '%s'. Disponible: %.2f, Demandé: %.2f",
                productName, available, requested
        ));
    }
}