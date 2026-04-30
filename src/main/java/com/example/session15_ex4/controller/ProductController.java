package com.example.session15_ex4.controller;

import com.example.session15_ex4.repository.ProductRepository;
import com.example.session15_ex4.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/discount")
    public String showDiscountForm(Model model) {
        model.addAttribute("products", productRepository.findAll());
        return "discount-form";
    }

    @PostMapping("/discount")
    public String applyDiscount(
            @RequestParam String categoryName,
            @RequestParam Double discountPercentage,
            Model model) {
        try {
            String successMessage = productService.updateBulkPrice(categoryName, discountPercentage);
            model.addAttribute("success", successMessage);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("products", productRepository.findAll());
        return "discount-form";
    }
}