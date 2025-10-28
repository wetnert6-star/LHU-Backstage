package com.example.lhubackend.ticket.repository;

import com.example.lhubackend.ticket.entity.TicketIssue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketIssueRepository extends JpaRepository<TicketIssue, Long> {
	List<TicketIssue> findByItemId(Long itemId);
}
