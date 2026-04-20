package com.ticngo.ticngo.repository;

import com.ticngo.ticngo.entity.Ticket;
import com.ticngo.ticngo.entity.Ticket.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;



public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    List<Ticket> findByClientId(Long clientId);

    List<Ticket> findBySessionId(Long sessionId);

    List<Ticket> findByStatus(TicketStatus status);

    @Query("SELECT t FROM Ticket t " +
           "WHERE (:status IS NULL OR t.status = :status) " +
           "AND (:clientId IS NULL OR t.client.id = :clientId) " +
           "AND (:showId IS NULL OR t.session.show.id = :showId) " +
           "ORDER BY t.createdAt DESC")
    List<Ticket> search(@Param("status") TicketStatus status,
                        @Param("clientId") Long clientId,
                        @Param("showId") Long showId);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    long countByStatus(@Param("status") TicketStatus status);

    @Query("SELECT t FROM Ticket t " +
           "LEFT JOIN FETCH t.client " +
           "LEFT JOIN FETCH t.session s " +
           "LEFT JOIN FETCH s.show " +
           "ORDER BY t.createdAt DESC")
    List<Ticket> findAllWithDetails();

    @Query("SELECT t FROM Ticket t " +
           "LEFT JOIN FETCH t.session s " +
           "LEFT JOIN FETCH s.show " +
           "WHERE t.client.id = :clientId " +
           "ORDER BY t.createdAt DESC")
    List<Ticket> findByClientIdWithDetails(@Param("clientId") Long clientId);
}
