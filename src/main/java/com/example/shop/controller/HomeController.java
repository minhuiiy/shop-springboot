package com.example.shop.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.shop.entity.Product;
import com.example.shop.service.ProductService;


@Controller
public class HomeController {

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    // Trang chủ: danh sách sản phẩm
    @GetMapping("/")
    public String home(@RequestParam(value = "search", required = false) String search,
                        Model model) {
        List<Product> products;
        if (search != null && !search.isBlank()) {
            products = productService.search(search);
            model.addAttribute("search", search);
        } else {
            products = productService.getAllProducts();
        }
        model.addAttribute("products", products);
        return "index";
    }
    
    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        Product p = productService.getProductById(id);
        model.addAttribute("product", p);
        return "product-detail";
    }
    
}