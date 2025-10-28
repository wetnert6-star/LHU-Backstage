package com.example.lhubackend.ticket.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_serial")
@Data
public class TicketSerial {
    public enum Status { REDEEMABLE, REDEEMED, EXPIRED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long serialId;

    private Long issueId;
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime redeemedAt;
    private Long redeemedBy;
}
