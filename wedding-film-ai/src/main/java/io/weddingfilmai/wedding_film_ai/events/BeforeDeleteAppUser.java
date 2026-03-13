package io.weddingfilmai.wedding_film_ai.events;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class BeforeDeleteAppUser {

    private UUID id;

}
