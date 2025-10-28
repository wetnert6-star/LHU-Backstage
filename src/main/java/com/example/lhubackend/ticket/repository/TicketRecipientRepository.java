package com.example.lhubackend.ticket.repository;

import com.example.lhubackend.ticket.entity.TicketRecipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRecipientRepository extends JpaRepository<TicketRecipient, Long> {
	List<TicketRecipient> findByOwnerUserId(Long ownerUserId);
	List<TicketRecipient> findByOwnerUserIdIsNull();
	List<TicketRecipient> findBySerialIdIn(java.util.Collection<Long> serialIds);
}
