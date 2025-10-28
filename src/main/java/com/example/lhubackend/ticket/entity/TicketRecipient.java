package com.example.lhubackend.ticket.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ticket_recipient")
@Data
public class TicketRecipient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recipientId;

    private Long serialId;
    private Long ownerUserId;
    private String ownerName;
}
