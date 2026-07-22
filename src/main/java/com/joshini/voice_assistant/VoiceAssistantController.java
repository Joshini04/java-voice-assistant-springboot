package com.joshini.voice_assistant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// This class is the "doorway" between the internet and our Java logic.
// @RestController tells Spring Boot: "this class handles web requests."
// When someone sends a request to /api/speak, the speak() method below runs,
// calls generateSpeech() from ElevenLabsTTS.java, and sends the audio back.


@RestController //tells Spring "this class handles web requests"
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VoiceAssistantController {

    // Runs when a POST request hits /api/speak
    // Expects JSON like: { "text": "hello" }
    // Returns: the generated audio (mp3 bytes) directly as the response
    @PostMapping("/speak")
    public ResponseEntity<?> speak(@RequestBody Map<String, String> body) {
        String text = body.get("text");

        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "text is required"));
        }
        System.out.println("Speech requested for text: " + text);
        return ResponseEntity.ok().body(Map.of("status", "logged", "text", text));
        
    }
}