package com.ticketing.repository;

import com.ticketing.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT t FROM Ticket t WHERE t.event.id = :eventId AND t.status = 'AVAILABLE'")
    List<Ticket> findAvailableByEventId(Long eventId);

    @Query("SELECT t FROM Ticket t WHERE t.customerEmail = :email")
    List<Ticket> findByCustomerEmail(String email);

    // Atomically select a single available ticket for update (pessimistic lock).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findFirstByEvent_IdAndStatusOrderByIdAsc(Long eventId, String status);
}
