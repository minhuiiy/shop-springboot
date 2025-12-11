package com.example.shop.service;

import java.util.List;

import com.example.shop.entity.Product;

public interface ProductService {
    
    List<Product> getAllProducts();

    Product getProductById(Long id);

    Product saveProduct(Product product);

    void deleteProduct(Long id);

    List<Product> search(String keyword);
}
