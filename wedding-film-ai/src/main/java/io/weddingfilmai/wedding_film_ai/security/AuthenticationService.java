package io.weddingfilmai.wedding_film_ai.security;
import io.weddingfilmai.wedding_film_ai.repos.AppUserRepository;
import io.weddingfilmai.wedding_film_ai.domain.AppUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationResponse register(RegisterRequest request) {
        // 1. Φτιάχνουμε τον νέο χρήστη
        AppUser user = new AppUser();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // Κρυπτογράφηση!
        user.setBusinessName(request.getBusinessName());

        // 2. Τον σώζουμε στη Βάση Δεδομένων
        repository.save(user);

        // 3. Του φτιάχνουμε το Token και το επιστρέφουμε
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        // 1. Το Spring Security ελέγχει αν το email και το password είναι σωστά
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. Αν είναι σωστά, βρίσκουμε τον χρήστη από τη βάση
        var user = repository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow();

        // 3. Του φτιάχνουμε ένα νέο Token
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }
}