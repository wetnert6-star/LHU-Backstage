package com.example.lhubackend.ticket.repository;

import com.example.lhubackend.ticket.entity.TicketItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketItemRepository extends JpaRepository<TicketItem, Long> { }
