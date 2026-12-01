package com.gracjand.deliveryoptimizer.exception;

public class ProductDuplicateException extends RuntimeException {
    public ProductDuplicateException(String name) {
        super("Product with name \"" + name + "\" already exists");
    }
}
