package com.ticngo.ticngo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String ticketNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pricing_category_id", nullable = false)
    private PricingCategory pricingCategory;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal pricePaid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TicketStatus status = TicketStatus.VALID;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum TicketStatus {
        VALID, CANCELLED, REFUNDED;

        public String getLabel() {
            return switch (this) {
                case VALID -> "Valide";
                case CANCELLED -> "Annulé";
                case REFUNDED -> "Remboursé";
            };
        }
    }

    @PrePersist
    public void generateTicketNumber() {
        if (this.ticketNumber == null) {
            this.ticketNumber = "TNG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
}
