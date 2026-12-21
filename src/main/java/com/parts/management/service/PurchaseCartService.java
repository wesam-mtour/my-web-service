package com.parts.management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.parts.management.model.PurchaseCart;
import com.parts.management.repository.PurchaseCartRepository;

@Service
public class PurchaseCartService {

    @Autowired
    private PurchaseCartRepository purchaseCartRepository;

    public boolean existsByProductId(int id) {
        boolean flag = purchaseCartRepository.existsByProductId(id);
        return flag;

    }

    public void save(PurchaseCart product) {
        purchaseCartRepository.save(product);

    }

}
