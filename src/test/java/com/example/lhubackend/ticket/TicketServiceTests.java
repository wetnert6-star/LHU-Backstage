package com.example.lhubackend.ticket;

import com.example.lhubackend.ticket.dto.DecodeQRCodeResponse;
import com.example.lhubackend.ticket.entity.TicketIssue;
import com.example.lhubackend.ticket.entity.TicketItem;
import com.example.lhubackend.ticket.entity.TicketRecipient;
import com.example.lhubackend.ticket.entity.TicketSerial;
import com.example.lhubackend.ticket.repository.*;
import com.example.lhubackend.ticket.service.TicketService;
import com.example.lhubackend.ticket.service.impl.TicketServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

class TicketServiceTests {

    TicketRecipientRepository recipientRepo;
    TicketSerialRepository serialRepo;
    TicketIssueRepository issueRepo;
    TicketItemRepository itemRepo;
    TicketService service;

    @BeforeEach
    void setup() {
        recipientRepo = Mockito.mock(TicketRecipientRepository.class);
        serialRepo = Mockito.mock(TicketSerialRepository.class);
        issueRepo = Mockito.mock(TicketIssueRepository.class);
        itemRepo = Mockito.mock(TicketItemRepository.class);
        service = new TicketServiceImpl(recipientRepo, serialRepo, issueRepo, itemRepo);
    }

    @Test
    void generateQrImage_ok() {
        BufferedImage img = service.generateQrImage(List.of(101L, 102L), 256);
        Assertions.assertNotNull(img);
        Assertions.assertEquals(256, img.getWidth());
        Assertions.assertEquals(256, img.getHeight());
    }

    @Test
    void redeemInfo_ok() {
        // prepare entities
        TicketRecipient rec = new TicketRecipient();
        rec.setRecipientId(101L);
        rec.setSerialId(201L);
        rec.setOwnerUserId(301L);
        rec.setOwnerName("UserA");

        TicketSerial serial = new TicketSerial();
        serial.setSerialId(201L);
        serial.setIssueId(401L);
        serial.setSerialNumber("S-001");
        serial.setStatus(TicketSerial.Status.REDEEMABLE);

        TicketIssue issue = new TicketIssue();
        issue.setIssueId(401L);
        issue.setItemId(501L);
        issue.setRedeemableCount(10);
        issue.setRedeemedCount(0);

        TicketItem item = new TicketItem();
        item.setItemId(501L);
        item.setName("咖啡券");
        item.setAmount(80);
        item.setRestrictStore(false);
        item.setExpiryDate(LocalDateTime.now().plusDays(7));

        Mockito.when(recipientRepo.findById(101L)).thenReturn(Optional.of(rec));
        Mockito.when(serialRepo.findById(201L)).thenReturn(Optional.of(serial));
        Mockito.when(issueRepo.findById(401L)).thenReturn(Optional.of(issue));
        Mockito.when(itemRepo.findById(501L)).thenReturn(Optional.of(item));

        DecodeQRCodeResponse resp = service.redeemInfo("101", null);
        Assertions.assertNotNull(resp);
        Assertions.assertEquals(1, resp.getTickets().size());
        Assertions.assertTrue(resp.getTickets().get(0).isRedeemable());
    }

    @Test
    void redeem_invalidStore_conflict() {
        TicketRecipient rec = new TicketRecipient();
        rec.setRecipientId(101L);
        rec.setSerialId(201L);

        TicketSerial serial = new TicketSerial();
        serial.setSerialId(201L);
        serial.setIssueId(401L);
        serial.setStatus(TicketSerial.Status.REDEEMABLE);

        TicketIssue issue = new TicketIssue();
        issue.setIssueId(401L);
        issue.setItemId(501L);

        TicketItem item = new TicketItem();
        item.setItemId(501L);
        item.setRestrictStore(true);
        item.setStoreUserId(999L);

        Mockito.when(recipientRepo.findById(101L)).thenReturn(Optional.of(rec));
        Mockito.when(serialRepo.findById(201L)).thenReturn(Optional.of(serial));
        Mockito.when(issueRepo.findById(401L)).thenReturn(Optional.of(issue));
        Mockito.when(itemRepo.findById(501L)).thenReturn(Optional.of(item));

        Assertions.assertThrows(IllegalStateException.class, () -> service.redeemInfo("101", 100L));
    }
}
