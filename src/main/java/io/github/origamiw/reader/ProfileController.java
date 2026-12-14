package io.github.origamiw.reader;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
class ProfileController {
    private static final String SESSION_KEY = Profile.class.getName();

    @GetMapping
    ResponseEntity<Profile> read(HttpSession session) {
        Profile current = (Profile) session.getAttribute(SESSION_KEY);
        return response(current == null ? Profile.SAMPLE : current);
    }

    @PutMapping
    ResponseEntity<Profile> replace(@Valid @RequestBody Profile profile, HttpSession session) {
        session.setAttribute(SESSION_KEY, profile);
        return response(profile);
    }

    @PostMapping("/reset")
    ResponseEntity<Profile> reset(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return response(Profile.SAMPLE);
    }

    private ResponseEntity<Profile> response(Profile profile) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profile);
    }

    record Problem(String message, Map<String, String> errors) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problem> validationError(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getFieldErrors().forEach(field ->
                errors.putIfAbsent(field.getField(), field.getDefaultMessage()));
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                .body(new Problem("Check the highlighted fields.", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Problem> invalidJson() {
        return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                .body(new Problem("Send a JSON object containing exactly four strings: "
                        + "displayName, contactInfo, signature and avatar.", Map.of()));
    }
}
