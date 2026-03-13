package io.weddingfilmai.wedding_film_ai.model;

import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class AiResultDTO {

    private UUID id;

    @Size(max = 255)
    private String moduleType;

    private String content;

    private Integer version;

    private UUID project;

}
