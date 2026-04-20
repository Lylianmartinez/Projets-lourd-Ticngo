package com.ticngo.ticngo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ShowForm {

    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    private String posterUrl;

    private Long venueId;

    private List<Long> tagIds = new ArrayList<>();

    private Integer durationMinutes;

    private String shortDescription;

    private String longDescription;

    private String language;

    private Integer minAge;

    /** URLs de photos séparées par des retours à la ligne */
    private String photoUrlsText;
}
