package com.demo.controller;

import com.demo.dto.ProductResponse;
import com.demo.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** Active products the logged-in customer has not already registered. */
    @GetMapping("/available")
    public List<ProductResponse> available(Authentication authentication) {
        return productService.availableProducts(authentication.getName());
    }
}
