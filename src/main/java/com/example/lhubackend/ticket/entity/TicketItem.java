package com.example.lhubackend.ticket.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_item")
@Data
public class TicketItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;

    private String name;
    private Integer amount;
    private Boolean restrictStore;
    private Long storeUserId;
    private LocalDateTime expiryDate;
}
