package com.theara.shop.service.impl;

import com.theara.shop.entity.Customer;
import com.theara.shop.exception.ApiException;
import com.theara.shop.repository.CustomerRepository;
import com.theara.shop.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public Customer upsert(Long telegramId, String firstName, String lastName, String username) {
        Customer customer = customerRepository.findByTelegramId(telegramId)
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setTelegramId(telegramId);
                    return c;
                });
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setUsername(username);
        return customerRepository.save(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Customer requireByTelegramId(Long telegramId) {
        return customerRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> ApiException.notFound("Customer"));
    }
}
