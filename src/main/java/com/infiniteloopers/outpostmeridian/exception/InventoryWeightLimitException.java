package com.infiniteloopers.outpostmeridian.exception;

//Vores egen brugerdefinerede exception der kaldes når vægten i inventory overstiger grænsen.
public class InventoryWeightLimitException extends Exception {
    public InventoryWeightLimitException(String message) {
        super(message);
    }
}
