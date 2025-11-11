package com.example.customer_support_service.controller;

import com.example.customer_support_service.Enum.TicketStatus;
import com.example.customer_support_service.dto.TicketDTO;
import com.example.customer_support_service.response.ApiResponse;
import com.example.customer_support_service.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketDTO>> getTicket(@PathVariable Long id) {
        log.info("GET request for ticket id: {}", id);
        TicketDTO ticket = ticketService.getTicketById(id);
        return ResponseEntity.ok(ApiResponse.success(ticket));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TicketDTO>>> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        log.info("GET request for all tickets - page: {}, size: {}", page, size);
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<TicketDTO> tickets = ticketService.getAllTickets(PageRequest.of(page, size, sort));
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<Page<TicketDTO>>> getTicketsByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("GET request for tickets by customer id: {}", customerId);
        Page<TicketDTO> tickets = ticketService.getTicketsByCustomerId(customerId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<TicketDTO>>> getTicketsByStatus(
            @PathVariable TicketStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("GET request for tickets by status: {}", status);
        Page<TicketDTO> tickets = ticketService.getTicketsByStatus(status, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(tickets));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TicketDTO>> createTicket(@Valid @RequestBody TicketDTO ticketDTO) {
        log.info("POST request to create ticket");
        TicketDTO created = ticketService.createTicket(ticketDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ticket created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketDTO>> updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody TicketDTO ticketDTO) {

        log.info("PUT request to update ticket id: {}", id);
        TicketDTO updated = ticketService.updateTicket(id, ticketDTO);
        return ResponseEntity.ok(ApiResponse.success("Ticket updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTicket(@PathVariable Long id) {
        log.info("DELETE request for ticket id: {}", id);
        ticketService.deleteTicket(id);
        return ResponseEntity.ok(ApiResponse.success("Ticket deleted successfully", null));
    }


    @GetMapping("/thread-info")
    public Map<String, Object> getThreadInfo() {
        Thread currentThread = Thread.currentThread();

        Map<String, Object> threadInfo = new HashMap<>();
        threadInfo.put("threadName", currentThread.getName());
        threadInfo.put("threadId", currentThread.threadId());
        threadInfo.put("isVirtual", currentThread.isVirtual()); // TRUE for virtual threads
        threadInfo.put("threadClass", currentThread.getClass().getName());
        threadInfo.put("threadGroup", currentThread.getThreadGroup().getName());

        log.info("Thread Info - Name: {}, IsVirtual: {}, Class: {}",
                currentThread.getName(),
                currentThread.isVirtual(),
                currentThread.getClass().getName());

        return threadInfo;
    }

}
