package com.example.lhubackend.ticket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimTicketResponse {
    private Long recipientId;
    private Long serialId;
    private String serialNumber;
}
