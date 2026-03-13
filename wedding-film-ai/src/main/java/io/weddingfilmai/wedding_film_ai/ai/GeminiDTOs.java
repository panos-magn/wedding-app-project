package io.weddingfilmai.wedding_film_ai.ai;
import java.util.List;

public class GeminiDTOs {

    // Τι στέλνουμε στο Gemini
    public record Request(List<Content> contents) {}
    public record Content(List<Part> parts) {}
    public record Part(String text) {}

    // Τι μας απαντάει
    public record Response(List<Candidate> candidates) {}
    public record Candidate(Content content) {}
}