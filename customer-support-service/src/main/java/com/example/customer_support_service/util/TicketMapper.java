package com.example.customer_support_service.util;

import com.example.customer_support_service.dto.TicketDTO;
import com.example.customer_support_service.entity.Customer;
import com.example.customer_support_service.entity.SupportTicket;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketDTO toDTO(SupportTicket ticket) {
        if (ticket == null) return null;

        return TicketDTO.builder()
                .customerId(ticket.getCustomer().getId())
                .subject(ticket.getSubject())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .assignedTo(ticket.getAssignedTo())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

    public SupportTicket toEntity(TicketDTO dto, Customer customer) {
        if (dto == null) return null;

        return SupportTicket.builder()
                .customer(customer)
                .subject(dto.getSubject())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .priority(dto.getPriority())
                .assignedTo(dto.getAssignedTo())
                .build();
    }

    public void updateEntityFromDTO(TicketDTO dto, SupportTicket ticket) {
        ticket.setSubject(dto.getSubject());
        ticket.setDescription(dto.getDescription());
        if (dto.getStatus() != null) {
            ticket.setStatus(dto.getStatus());
        }
        if (dto.getPriority() != null) {
            ticket.setPriority(dto.getPriority());
        }
        ticket.setAssignedTo(dto.getAssignedTo());
    }


}
