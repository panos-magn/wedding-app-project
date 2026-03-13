package io.weddingfilmai.wedding_film_ai.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 1. Ποια Frontends επιτρέπεται να μας μιλάνε;
        // Βάζουμε το 3000 (κλασικό React) και το 5173 (αν χρησιμοποιήσεις Vite που είναι πιο μοντέρνο)
        config.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));

        // 2. Τι είδους requests επιτρέπονται; (Όλα τα βασικά)
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // 3. Τι πληροφορίες επιτρέπεται να στέλνουν;
        // Το "Authorization" είναι ΤΟ ΠΙΟ ΣΗΜΑΝΤΙΚΟ γιατί από εκεί θα περνάει το JWT Token!
        config.setAllowedHeaders(Arrays.asList("Origin", "Content-Type", "Accept", "Authorization"));

        // 4. Επιτρέπουμε να περνάνε τα credentials ασφαλώς
        config.setAllowCredentials(true);

        // 5. Εφαρμόζουμε αυτούς τους κανόνες σε ΟΛΑ τα API endpoints μας (/**)
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}