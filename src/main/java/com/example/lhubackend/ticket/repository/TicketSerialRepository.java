package com.example.lhubackend.ticket.repository;

import com.example.lhubackend.ticket.entity.TicketSerial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketSerialRepository extends JpaRepository<TicketSerial, Long> {
	List<TicketSerial> findByIssueId(Long issueId);
}
