package com.example.customer_support_service.repo;

import com.example.customer_support_service.Enum.CustomerStatus;
import com.example.customer_support_service.Enum.TicketStatus;
import com.example.customer_support_service.entity.Customer;
import com.example.customer_support_service.entity.SupportTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<SupportTicket, Long> {

    Page<SupportTicket> findByCustomerId(Long customerId, Pageable pageable);

    Page<SupportTicket> findByStatus(TicketStatus status, Pageable pageable);

    @Query("SELECT t FROM SupportTicket t WHERE t.customer.id = :customerId AND t.status = :status")
    Page<SupportTicket> findByCustomerIdAndStatus(Long customerId, TicketStatus status, Pageable pageable);

}
