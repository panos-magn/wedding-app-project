package io.weddingfilmai.wedding_film_ai.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ProjectDTO {

    private UUID id;

    @NotNull
    @Size(max = 255)
    private String coupleNames;

    private LocalDate eventDate;

    @Size(max = 255)
    private String status;

    private Double packageAmount;

    private Boolean depositPaid;

    private String detailsJson;

    private UUID appUser;

}
