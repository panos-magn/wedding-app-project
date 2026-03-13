package io.weddingfilmai.wedding_film_ai.service;
import io.weddingfilmai.wedding_film_ai.ai.GeminiDTOs.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class GeminiService {

    // Διαβάζει το νέο κλειδί σου
    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String generateShotList(String projectInfo) {
        // Η διεύθυνση του Gemini (χρησιμοποιούμε το 1.5 Flash που είναι ταχύτατο και πανέξυπνο)
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Το Prompt μας (οδηγίες + δεδομένα μαζί)
        String prompt = "Είσαι ένας expert βιντεογράφος γάμου. Σου δίνω τα στοιχεία ενός γάμου και θέλω να μου γράψεις ένα αναλυτικό, κινηματογραφικό Shot List με 10 βασικά πλάνα που πρέπει να τραβήξω. Γράψε το όμορφα με bullets.\n\nΣτοιχεία γάμου: " + projectInfo;

        // Πακετάρισμα των δεδομένων με τη δομή της Google
        Request requestBody = new Request(List.of(
                new Content(List.of(new Part(prompt)))
        ));

        HttpEntity<Request> request = new HttpEntity<>(requestBody, headers);

        try {
            // Στέλνουμε το request!
            Response response = restTemplate.postForObject(url, request, Response.class);

            // "Ξεπακετάρουμε" την απάντηση
            if (response != null && !response.candidates().isEmpty()) {
                return response.candidates().get(0).content().parts().get(0).text();
            }
            return "Δεν βρέθηκε απάντηση.";
        } catch (Exception e) {
            return "Σφάλμα Gemini API: " + e.getMessage();
        }
    }
}