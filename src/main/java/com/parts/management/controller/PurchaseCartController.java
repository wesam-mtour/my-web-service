package com.parts.management.controller;

import com.parts.management.repository.PurchaseCartRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PurchaseCartController {

    private final PurchaseCartRepository purchaseCartRepository;

    public PurchaseCartController(PurchaseCartRepository purchaseCartRepository) {
        this.purchaseCartRepository = purchaseCartRepository;
    }

    @GetMapping
    @RequestMapping("/purchase-cart")
    public String showPurchaseCart(Model model) {

        model.addAttribute(
                "cartItems",
                purchaseCartRepository.findAllWithProducts());

        return "purchase-cart";
    }

    // حذف قطعة من السلة فقط
    @PostMapping("/purchase-cart/delete/{id}")
    public String deleteFromCart(@PathVariable Long id) {
        System.out.println("delete Id = " + id);
        purchaseCartRepository.deleteById(id);

        return "redirect:/purchase-cart";

    }
}