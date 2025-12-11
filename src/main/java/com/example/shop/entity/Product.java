package com.example.shop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=200) 
    private String name;

    @Lob
    private String description;
    
    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal price;

    @Column(name="image_url")
    private String imageUrl;

    private String category;

    @Column(name="created_at")
    private LocalDateTime createAt;

    @PrePersist
    public void PrePersist() {
        createAt = LocalDateTime.now();
    }
}
