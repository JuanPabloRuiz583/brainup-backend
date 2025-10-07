package br.com.fiap.brainup.controller;

import br.com.fiap.brainup.model.Player;
import br.com.fiap.brainup.repository.QuizRepository;
import br.com.fiap.brainup.service.SseHub;
import br.com.fiap.brainup.web.dto.ExitRequest;
import br.com.fiap.brainup.web.dto.StartRequest;
import br.com.fiap.brainup.web.dto.StartResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class QuizController {

    private final QuizRepository quizRepo;
    private final SseHub sseHub;

    // SSE endpoint for admin stream
    @GetMapping(path = "/stream/admin", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter adminStream() {
        return sseHub.openAdminChannel();
    }

    // Start a new player session
    @PostMapping(path = "/start", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StartResponse> begin(@RequestBody StartRequest request) {
        String playerName = Optional.ofNullable(request.getPlayerName())
                .map(String::trim)
                .filter(n -> !n.isEmpty())
                .orElse("Guest");

        Player player = quizRepo.addPlayer(playerName);

        SseEmitter emitter = new SseEmitter(0L);
        sseHub.registerPlayerEmitter(player.getId(), emitter);

        sseHub.notifyAdmins("player.joined", Map.of(
                "id", player.getId(),
                "name", player.getName(),
                "score", player.getScore(),
                "active", player.getActive()
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(new StartResponse(player.getId()));
    }

    // Player exit endpoint
    @PostMapping(path = "/exit", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> leave(@RequestBody ExitRequest request) {
        UUID playerId = request.getPlayerId();
        if (playerId == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "playerId is required"
            ));
        }

        quizRepo.markInactive(playerId);

        quizRepo.findPlayer(playerId).ifPresent(player -> {
            sseHub.disconnectPlayer(player.getId());
            sseHub.notifyAdmins("player.exited", Map.of(
                    "id", player.getId(),
                    "name", player.getName(),
                    "score", player.getScore(),
                    "active", player.getActive()
            ));
        });

        return ResponseEntity.ok(Map.of("ok", true));
    }

    // Optional: SSE endpoint for player stream (for local testing)
    // @GetMapping(path = "/stream/player/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    // public SseEmitter playerStream(@PathVariable("id") UUID playerId) {
    //     SseEmitter emitter = new SseEmitter(0L);
    //     sseHub.registerPlayerEmitter(playerId, emitter);
    //     return emitter;
    // }
}
