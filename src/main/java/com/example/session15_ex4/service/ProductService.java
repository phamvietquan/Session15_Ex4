package com.example.session15_ex4.service;

import com.example.session15_ex4.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public String updateBulkPrice(String categoryName, Double discountPercentage) {

        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Phần trăm giảm giá không hợp lệ. Vui lòng nhập từ 0 đến 100.");
        }

        int updatedRows = productRepository.applyBulkDiscount(categoryName, discountPercentage);

        if (updatedRows == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm nào để cập nhật cho danh mục này.");
        }

        return "Cập nhật thành công " + updatedRows + " sản phẩm.";
    }
}