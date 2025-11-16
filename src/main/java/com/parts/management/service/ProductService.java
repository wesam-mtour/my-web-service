package com.parts.management.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.parts.management.model.Product;

public interface ProductService {

        Page<Product> getAll(Pageable pageable) throws Exception;

        List<Product> getAll() throws Exception;

        void save(String productName, String productNumber, String barcode,
                        String category, String supplier, double purchasePrice, double salePrice,
                        int quantity, String description);

        void update(String itemName, String productName, String productNumber, String barcode,
                        String category, String supplier, double purchasePrice, double salePrice,
                        int quantity, String description);

        void delete(String item) throws Exception;

        Page<Product> search(String item, Pageable pageable) throws Exception;

        Product getProductById(int id);

        void updateProduct(Product product);

        void addProduct(Product product);

        boolean existsByProductName(String productName);

        List<Product> search1(String query);

        void deleteProduct(int id);

}
