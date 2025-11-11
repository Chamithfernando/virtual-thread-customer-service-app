package com.example.customer_support_service.service;


import com.example.customer_support_service.Enum.CustomerStatus;
import com.example.customer_support_service.Enum.TicketStatus;
import com.example.customer_support_service.dto.CustomerDTO;
import com.example.customer_support_service.dto.TicketDTO;
import com.example.customer_support_service.entity.Customer;
import com.example.customer_support_service.entity.SupportTicket;
import com.example.customer_support_service.exception.ResourceNotFoundException;
import com.example.customer_support_service.repo.CustomerRepository;
import com.example.customer_support_service.repo.TicketRepository;
import com.example.customer_support_service.util.CustomerMapper;
import com.example.customer_support_service.util.TicketMapper;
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
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CustomerRepository customerRepository;
    private final TicketMapper ticketMapper;

    @Cacheable(value = "tickets", key = "#id")
    public TicketDTO getTicketById(Long id) {
        log.debug("Fetching ticket with id: {}", id);
        SupportTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
        return ticketMapper.toDTO(ticket);
    }

    public Page<TicketDTO> getAllTickets(Pageable pageable) {
        log.debug("Fetching all tickets with pagination");
        return ticketRepository.findAll(pageable)
                .map(ticketMapper::toDTO);
    }

    public Page<TicketDTO> getTicketsByCustomerId(Long customerId, Pageable pageable) {
        log.debug("Fetching tickets for customer id: {}", customerId);
        return ticketRepository.findByCustomerId(customerId, pageable)
                .map(ticketMapper::toDTO);
    }

    public Page<TicketDTO> getTicketsByStatus(TicketStatus status, Pageable pageable) {
        log.debug("Fetching tickets by status: {}", status);
        return ticketRepository.findByStatus(status, pageable)
                .map(ticketMapper::toDTO);
    }

    @Transactional
    @CacheEvict(value = "tickets", allEntries = true)
    public TicketDTO createTicket(TicketDTO ticketDTO) {
        log.debug("Creating new ticket for customer id: {}", ticketDTO.getCustomerId());

        Customer customer = customerRepository.findById(ticketDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + ticketDTO.getCustomerId()));

        SupportTicket ticket = ticketMapper.toEntity(ticketDTO, customer);
        SupportTicket savedTicket = ticketRepository.save(ticket);
        log.info("Ticket created successfully with id: {}", savedTicket.getId());

        return ticketMapper.toDTO(savedTicket);
    }

    @Transactional
    @CacheEvict(value = "tickets", key = "#id")
    public TicketDTO updateTicket(Long id, TicketDTO ticketDTO) {
        log.debug("Updating ticket with id: {}", id);

        SupportTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));

        ticketMapper.updateEntityFromDTO(ticketDTO, ticket);
        SupportTicket updatedTicket = ticketRepository.save(ticket);
        log.info("Ticket updated successfully with id: {}", id);

        return ticketMapper.toDTO(updatedTicket);
    }

    @Transactional
    @CacheEvict(value = "tickets", key = "#id")
    public void deleteTicket(Long id) {
        log.debug("Deleting ticket with id: {}", id);

        if (!ticketRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + id);
        }

        ticketRepository.deleteById(id);
        log.info("Ticket deleted successfully with id: {}", id);
    }
}
