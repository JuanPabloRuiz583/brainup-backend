package br.com.fiap.brainup.service;

import br.com.fiap.brainup.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SseHub {

    private static final long TIMEOUT_DISABLED = 0L;
    private static final long RECONNECT_DELAY = 15_000L;

    private final QuizRepository quizRepository;

    // ADMINISTRATOR SSE STREAM
    public SseEmitter openAdminChannel() {
        SseEmitter adminEmitter = new SseEmitter(TIMEOUT_DISABLED);
        quizRepository.addAdminEmitter(adminEmitter);

        adminEmitter.onCompletion(() -> quizRepository.removeAdminEmitter(adminEmitter));
        adminEmitter.onTimeout(() -> quizRepository.removeAdminEmitter(adminEmitter));
        adminEmitter.onError(e -> quizRepository.removeAdminEmitter(adminEmitter));

        try {
            adminEmitter.send(SseEmitter.event()
                    .id(UUID.randomUUID().toString())
                    .name("ready")
                    .reconnectTime(RECONNECT_DELAY)
                    .data("admin-stream-ready"));
        } catch (Exception ex) {
            // handled by callbacks
        }

        return adminEmitter;
    }

    public void notifyAdmins(String type, Object payload) {
        List<SseEmitter> emitters = List.copyOf(quizRepository.getAdminEmitters());
        for (SseEmitter emitter : emitters) {
            sendSafely(emitter, type, payload);
        }
    }

    public void keepAliveAdmins() {
        notifyAdmins("ping", Map.of("timestamp", System.currentTimeMillis()));
    }

    public void terminateAllAdmins() {
        List<SseEmitter> emitters = List.copyOf(quizRepository.getAdminEmitters());
        for (SseEmitter emitter : emitters) {
            try { emitter.complete(); } catch (Exception ignored) {}
        }
        quizRepository.getAdminEmitters().clear();
    }

    // PLAYER SSE STREAM
    public void registerPlayerEmitter(UUID playerId, SseEmitter emitter) {
        quizRepository.putPlayerEmitter(playerId, emitter);

        emitter.onCompletion(() -> quizRepository.removePlayerEmitter(playerId));
        emitter.onTimeout(() -> quizRepository.removePlayerEmitter(playerId));
        emitter.onError(e -> quizRepository.removePlayerEmitter(playerId));

        sendSafely(emitter, "player.ready", Map.of("playerId", playerId));
    }

    public void sendToPlayer(UUID playerId, String type, Object payload) {
        SseEmitter emitter = quizRepository.getPlayerEmitters().get(playerId);
        if (emitter != null) {
            sendSafely(emitter, type, payload);
        }
    }

    public void disconnectPlayer(UUID playerId) {
        SseEmitter emitter = quizRepository.removePlayerEmitter(playerId);
        if (emitter != null) {
            try { emitter.complete(); } catch (Exception ignored) {}
        }
    }

    // UTILITY: SAFE SEND
    private void sendSafely(SseEmitter emitter, String event, Object content) {
        try {
            emitter.send(SseEmitter.event()
                    .name(event)
                    .data(content, MediaType.APPLICATION_JSON));
        } catch (Exception ex) {
            quizRepository.removeAdminEmitter(emitter);
            quizRepository.getPlayerEmitters().values().removeIf(e -> e == emitter);
        }
    }
}
