package com.ticngo.ticngo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TicketForm {

    private Long id;

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    @NotNull(message = "La séance est obligatoire")
    private Long sessionId;

    @NotNull(message = "Le tarif est obligatoire")
    private Long pricingCategoryId;

    @NotNull(message = "Le prix est obligatoire")
    private BigDecimal pricePaid;
}
