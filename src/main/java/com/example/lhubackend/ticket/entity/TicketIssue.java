package com.example.lhubackend.ticket.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_issue")
@Data
public class TicketIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long issueId;

    private Long itemId;
    private Integer redeemableCount;
    private Integer redeemedCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
