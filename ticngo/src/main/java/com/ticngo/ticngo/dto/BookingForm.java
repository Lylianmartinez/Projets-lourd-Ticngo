package com.ticngo.ticngo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingForm {

    @NotNull(message = "La séance est obligatoire")
    private Long sessionId;

    @NotNull(message = "Le tarif est obligatoire")
    private Long pricingCategoryId;

    @Min(value = 1, message = "Minimum 1 billet")
    @Max(value = 10, message = "Maximum 10 billets")
    private int quantity = 1;
}
