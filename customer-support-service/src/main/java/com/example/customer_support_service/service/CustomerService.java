package com.example.customer_support_service.service;


import com.example.customer_support_service.Enum.CustomerStatus;
import com.example.customer_support_service.dto.CustomerDTO;
import com.example.customer_support_service.entity.Customer;
import com.example.customer_support_service.exception.DuplicateResourceException;
import com.example.customer_support_service.exception.ResourceNotFoundException;
import com.example.customer_support_service.repo.CustomerRepository;
import com.example.customer_support_service.util.CustomerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Cacheable(value = "customers", key = "#id")
    public CustomerDTO getCustomerById(Long id) {
        log.debug("Fetching customer with id: {}", id);
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return customerMapper.toDTO(customer);
    }

    public Page<CustomerDTO> getAllCustomers(Pageable pageable) {
        log.debug("Fetching all customers with pagination");
        return customerRepository.findAll(pageable)
                .map(customerMapper::toDTO);
    }

    public Page<CustomerDTO> getCustomersByStatus(CustomerStatus status, Pageable pageable) {
        log.debug("Fetching customers by status: {}", status);
        return customerRepository.findByStatus(status, pageable)
                .map(customerMapper::toDTO);
    }

    public Page<CustomerDTO> searchCustomers(String keyword, Pageable pageable) {
        log.debug("Searching customers with keyword: {}", keyword);
        return customerRepository.searchCustomers(keyword, pageable)
                .map(customerMapper::toDTO);
    }

    @Transactional
    @CacheEvict(value = "customers", allEntries = true)
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        log.debug("Creating new customer: {}", customerDTO.getEmail());

        if (customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new DuplicateResourceException("Customer already exists with email: " + customerDTO.getEmail());
        }

        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with id: {}", savedCustomer.getId());

        return customerMapper.toDTO(savedCustomer);
    }

    @Transactional
    @CacheEvict(value = "customers", key = "#id")
    public CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO) {
        log.debug("Updating customer with id: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        if (!customer.getEmail().equals(customerDTO.getEmail()) &&
                customerRepository.existsByEmail(customerDTO.getEmail())) {
            throw new DuplicateResourceException("Customer already exists with email: " + customerDTO.getEmail());
        }

        customerMapper.updateEntityFromDTO(customerDTO, customer);
        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer updated successfully with id: {}", id);

        return customerMapper.toDTO(updatedCustomer);
    }

    @Transactional
    @CacheEvict(value = "customers", key = "#id")
    public void deleteCustomer(Long id) {
        log.debug("Deleting customer with id: {}", id);

        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }

        customerRepository.deleteById(id);
        log.info("Customer deleted successfully with id: {}", id);
    }
}
