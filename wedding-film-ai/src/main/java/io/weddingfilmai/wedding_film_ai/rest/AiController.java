package io.weddingfilmai.wedding_film_ai.rest;import io.weddingfilmai.wedding_film_ai.model.ProjectDTO;
import io.weddingfilmai.wedding_film_ai.service.GeminiService; // Αλλάξαμε το import
import io.weddingfilmai.wedding_film_ai.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final ProjectService projectService;
    private final GeminiService geminiService; // Το αλλάξαμε εδώ

    public AiController(ProjectService projectService, GeminiService geminiService) { // Και εδώ
        this.projectService = projectService;
        this.geminiService = geminiService;
    }

    @PostMapping("/projects/{id}/shot-list")
    public ResponseEntity<Map<String, String>> generateShotList(@PathVariable UUID id) {
        ProjectDTO project = projectService.get(id);

        String info = String.format("Ζευγάρι: %s, Ημερομηνία: %s, Λεπτομέρειες: %s",
                project.getCoupleNames(), project.getEventDate(), project.getDetailsJson());

        // Τώρα καλεί το Gemini!
        String aiResult = geminiService.generateShotList(info);

        return ResponseEntity.ok(Map.of("shotList", aiResult));
    }
}