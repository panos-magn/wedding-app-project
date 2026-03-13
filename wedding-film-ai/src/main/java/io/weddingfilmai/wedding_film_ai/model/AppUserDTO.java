package io.weddingfilmai.wedding_film_ai.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class AppUserDTO {

    private UUID id;

    @NotNull
    @Size(max = 255)
    @AppUserEmailUnique
    private String email;

    @NotNull
    @Size(max = 255)
    private String password;

    @Size(max = 255)
    private String openAiKey;

    @Size(max = 255)
    private String businessName;

    @Size(max = 255)
    private String brandColorPrimary;

    @Size(max = 255)
    private String logoUrl;

}
