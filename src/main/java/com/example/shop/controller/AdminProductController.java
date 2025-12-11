package com.example.shop.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.shop.entity.Product;
import com.example.shop.service.ProductService;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // Danh sách sản phẩm (admin)
    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/product-list";
    }

    // Form thêm mới
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("title", "Thêm sản phẩm");
        return "admin/product-form";
    }

    // Form sửa
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product p = productService.getProductById(id);
        model.addAttribute("product", p);
        model.addAttribute("title", "Sửa sản phẩm");
        return "admin/product-form";
    }

    // Submit form (cả thêm mới lẫn sửa)
    @PostMapping("/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                            @RequestParam String name,
                            @RequestParam String description,
                            @RequestParam BigDecimal price,
                            @RequestParam(required = false) String imageUrl,
                            @RequestParam(required = false) String category) {

        Product p;
        if (id != null) {
            p = productService.getProductById(id);
            p.setName(name);
            p.setDescription(description);
            p.setPrice(price);
            p.setImageUrl(imageUrl);
            p.setCategory(category);
        } else {
            p = Product.builder()
                    .name(name)
                    .description(description)
                    .price(price)
                    .imageUrl(imageUrl)
                    .category(category)
                    .build();
        }
        productService.saveProduct(p);
        return "redirect:/admin/products";
    }

    // Xóa
    @GetMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/admin/products";
    }
}
