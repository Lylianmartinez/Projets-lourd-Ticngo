package com.ticngo.ticngo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class SessionForm {

    private Long id;

    @NotNull(message = "Le spectacle est obligatoire")
    private Long showId;

    @NotNull(message = "La date/heure est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateTime;

    private Integer totalSeats;

    private Integer availableSeats;
}
