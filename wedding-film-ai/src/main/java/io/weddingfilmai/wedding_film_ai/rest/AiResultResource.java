package io.weddingfilmai.wedding_film_ai.rest;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.weddingfilmai.wedding_film_ai.model.AiResultDTO;
import io.weddingfilmai.wedding_film_ai.service.AiResultService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/api/aiResults", produces = MediaType.APPLICATION_JSON_VALUE)
public class AiResultResource {

    private final AiResultService aiResultService;

    public AiResultResource(final AiResultService aiResultService) {
        this.aiResultService = aiResultService;
    }

    @GetMapping
    public ResponseEntity<List<AiResultDTO>> getAllAiResults() {
        return ResponseEntity.ok(aiResultService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AiResultDTO> getAiResult(@PathVariable(name = "id") final UUID id) {
        return ResponseEntity.ok(aiResultService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<UUID> createAiResult(@RequestBody @Valid final AiResultDTO aiResultDTO) {
        final UUID createdId = aiResultService.create(aiResultDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UUID> updateAiResult(@PathVariable(name = "id") final UUID id,
            @RequestBody @Valid final AiResultDTO aiResultDTO) {
        aiResultService.update(id, aiResultDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteAiResult(@PathVariable(name = "id") final UUID id) {
        aiResultService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
