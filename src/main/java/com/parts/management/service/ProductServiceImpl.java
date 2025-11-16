package com.parts.management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.parts.management.error.exceptions.ConflictException;
import com.parts.management.model.Product;
import com.parts.management.repository.ProductRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Page<Product> getAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // public Page<Product> getAll(Pageable pageable) {
    // return productRepository.findAll(pageable);
    // }

    public Page<Product> search(String search, Pageable pageable) {
        return productRepository.searchProducts(search, pageable);
    }

    public void save(String productName, String productNumber, String barcode,
            String category, String supplier,
            double purchasePrice, double salePrice, int quantity, String description) {

        if (!productRepository.findExactName(productName).isEmpty()) {
            throw new ConflictException("اسم الصنف المراد اضافته موجود  مسبقا");
        }
        if (!productRepository.findExactNumber(productNumber).isEmpty()) {
            throw new ConflictException("رقم الصنف المراد اضافته موجود  مسبقا");
        }

        Product product = new Product();
        product.setProductName(productName);
        product.setProductNumber(productNumber);
        product.setBarcode(barcode);
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setPurchasePrice(purchasePrice);
        product.setSalePrice(salePrice);
        product.setQuantity(quantity);
        product.setDescription(description);
        productRepository.save(product);
    }

    public void update(String itemName, String productName, String productNumber, String barcode, String category,
            String supplier, double purchasePrice, double salePrice, int quantity, String description) {

        List<Product> p = productRepository.findExactName(itemName);

        if (p.isEmpty()) {
            throw new ConflictException("اسم الصنف المراد تعديله غير موجود مسبقا");
        }
        Product item = p.get(0);
        p = productRepository.findExactName(productName);
        if (!p.isEmpty() && !item.getProductName().equals(productName)) {
            throw new ConflictException(" اسم الصنف الجديد موجود  لصنف اخر");
        }
        p.clear();
        p = productRepository.findExactNumber(productNumber);
        if (!p.isEmpty() && !item.getProductNumber().equals(productNumber)) {
            throw new ConflictException("رقم الصنف الجديد موجود لصنف اخر");
        }

        item.setProductName(productName);
        item.setProductNumber(productNumber);
        item.setBarcode(barcode);
        item.setCategory(category);
        item.setSupplier(supplier);
        item.setPurchasePrice(purchasePrice);
        item.setSalePrice(salePrice);
        item.setQuantity(quantity);
        item.setDescription(description);
        productRepository.save(item);
    }

    @Transactional
    public void delete(String item) throws Exception {

        List<Product> products = productRepository.findExactName(item);
        if (products.isEmpty()) {
            throw new ConflictException("الصنف المراد حذفه غير موجود مسبقا");
        }
        productRepository.delete(products.get(0));
    }

    @Override
    public List<Product> getAll() throws Exception {
        // TODO Auto-generated method stub
        return productRepository.findAll();
    }

    @Override
    public Product getProductById(int id) {
        // TODO Auto-generated method stub
        return productRepository.findById(id).orElse(null); // Return null if not found
    }

    @Override
    @Transactional
    public void updateProduct(Product product) {
        String newName = product.getProductName();
        int productId = product.getId();

        // Check if another product with the same name exists (excluding the current
        // product)
        boolean productWithSameName = productRepository.existsByProductNameAndIdNot(newName, productId);
        if (productWithSameName) {
            throw new ConflictException("Another product with the name '" + newName + "' already exists.");
        }

        productRepository.save(product);
    }

    @Override
    public void addProduct(Product product) {
        // TODO Auto-generated method stub
        boolean exists = productRepository.existsByProductName(product.getProductName());
        if (exists) {
            throw new ConflictException(
                    "Add Another product with the name '" + product.getProductName() + "' already exists.");
        }
        productRepository.save(product);
    }

    @Override
    public boolean existsByProductName(String productName) {
        // TODO Auto-generated method stub
        return productRepository.existsByProductName(productName);
    }

    @Override
    public List<Product> search1(String query) {
        // TODO Auto-generated method stub
        return productRepository.findByProductNameContainingIgnoreCaseOrProductNumberContainingIgnoreCase(query, query);
    }

    public void deleteProduct(int id) {
        productRepository.deleteById(id);
    }

}
