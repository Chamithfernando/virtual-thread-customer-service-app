package com.example.customer_support_service.util;

import com.example.customer_support_service.dto.CustomerDTO;
import com.example.customer_support_service.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerDTO toDTO(Customer customer) {
        if (customer == null) return null;

        return CustomerDTO.builder()
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .status(customer.getStatus())
                .companyName(customer.getCompanyName())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    public Customer toEntity(CustomerDTO dto) {
        if (dto == null) return null;

        return Customer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .status(dto.getStatus())
                .companyName(dto.getCompanyName())
                .build();
    }

    public void updateEntityFromDTO(CustomerDTO dto, Customer customer) {
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setCompanyName(dto.getCompanyName());
        if (dto.getStatus() != null) {
            customer.setStatus(dto.getStatus());
        }
    }


}
