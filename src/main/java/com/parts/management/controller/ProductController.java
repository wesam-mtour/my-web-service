package com.parts.management.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.parts.management.service.ProductService;
import com.parts.management.model.Product;
import org.springframework.ui.Model;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    // this is for search box needed
    @GetMapping("/api/products")
    @ResponseBody
    public List<Product> searchProductsApi(@RequestParam("query") String query) {
        return productService.search1(query); // Return just List<Product>, not Page
    }

    // list all products,,, query here not used because we used the above api needed
    @GetMapping("/products")
    public String viewProducts(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model) throws Exception {
        Pageable pageable = PageRequest.of(page, size);

        // Get all products with pagination
        Page<Product> productPage = productService.getAll(pageable);

        model.addAttribute("productPage", productPage);
        model.addAttribute("currentPage", page);
        return "product-list"; // The name of your template
    }

    // @GetMapping("/products")
    // public String viewProducts(Model model) throws Exception {
    // // Page loads once. Search is handled via AJAX.
    // return "product-list";
    // }

    // New method to get product details by ID needed
    @GetMapping("/products/{id}")
    @ResponseBody // This will return the response as JSON
    public Product getProductDetails(@PathVariable("id") int id) {
        return productService.getProductById(id); // Fetch product by ID
    }

    @PostMapping("/products/update") // needed
    @ResponseBody
    public String updateProduct(@RequestBody Product product) {
        productService.updateProduct(product);
        return "success";
    }

    @PostMapping("/products/add") // needed
    @ResponseBody
    public String addProduct(@RequestBody Product product) {
        productService.addProduct(product);
        return "success";
    }

    @DeleteMapping("/products/{id}") // needed
    public ResponseEntity<Void> deleteProduct(@PathVariable int id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}
