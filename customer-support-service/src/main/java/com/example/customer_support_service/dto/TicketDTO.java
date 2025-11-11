package com.example.customer_support_service.dto;

import com.example.customer_support_service.Enum.TicketPriority;
import com.example.customer_support_service.Enum.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {

    private Long id;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Description is required")
    private String description;

    private TicketStatus status;
    private TicketPriority priority;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
