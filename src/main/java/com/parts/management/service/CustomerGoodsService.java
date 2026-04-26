package com.parts.management.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.parts.management.error.exceptions.ConflictException;
import com.parts.management.model.Customer;
import com.parts.management.model.CustomerGoods;
import com.parts.management.repository.CustomerGoodsRepository;
import com.parts.management.repository.CustomerRepository;

@Service
public class CustomerGoodsService {

    @Autowired
    private CustomerGoodsRepository customerGoodsRepository;
    @Autowired
    private CustomerRepository customerRepository;

    public void addgoods(CustomerGoods customerGoods) {

        customerGoods.setCustomerId(customerGoods.getCustomerId().trim());
        Customer c = customerRepository.findByName(customerGoods.getCustomerId().trim());

        if (c == null) {
            System.out.println("not foundddddddddddddd");

            throw new ConflictException(
                    "the customer not found with id = " + customerGoods.getCustomerId());
        }
        customerGoods.setTotal(customerGoods.getQuantity() * customerGoods.getSalePrice());
        if (customerGoods.getDate() == null) {
            customerGoods.setDate(java.time.LocalDateTime.now());

        }
        customerGoodsRepository.save(customerGoods);
    }

    public List<CustomerGoods> getAllGoods() {
        List<CustomerGoods> goodsList = customerGoodsRepository.findAllByOrderByDateAsc();
        return goodsList;

    }

    public List<CustomerGoods> getCustomerGoods(String name, LocalDateTime from, LocalDateTime to) {
        List<CustomerGoods> goodsList = customerGoodsRepository
                .findByCustomerIdAndDateBetweenOrderByDateAsc(name, from, to);
        return goodsList;

    }

    public LocalDateTime findMinDateByCustomer(String name) {
        LocalDateTime minDate = customerGoodsRepository.findMinDateByCustomer(name);
        return minDate;

    }

    public int getCustomerPreviousBalance(String name, LocalDateTime date) {
        int prevTotal = customerGoodsRepository.getPreviousBalance(name, date);
        return prevTotal;

    }

    public int getCustomerNegativeTotal(String name, LocalDateTime from, LocalDateTime to) {
        int prevTotal = customerGoodsRepository.getNegativeTotal(name, from, to);
        return prevTotal;

    }

}
