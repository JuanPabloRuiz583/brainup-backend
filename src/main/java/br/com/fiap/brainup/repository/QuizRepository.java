package br.com.fiap.brainup.repository;

import br.com.fiap.brainup.model.Alternative;
import br.com.fiap.brainup.model.Player;
import br.com.fiap.brainup.model.Question;
import br.com.fiap.brainup.model.Quiz;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class QuizRepository {

    // Quiz com Lists thread-safe conforme o diagrama (players/questions podem ser alterados em runtime)
    private final Quiz quiz =
            new Quiz(UUID.randomUUID(), new CopyOnWriteArrayList<>(), new CopyOnWriteArrayList<>());

    // SSE para admin (thread-safe)
    private final List<SseEmitter> adminEmitters = new CopyOnWriteArrayList<>();

    // SSE por jogador (thread-safe)
    private final Map<UUID, SseEmitter> playerEmitters = new ConcurrentHashMap<>();

    public QuizRepository() {
        // ===== Seed mínimo de perguntas/alternativas (exemplo) =====
        Question q1 = new Question(UUID.randomUUID(), "Qual a capital do Brasil?", new ArrayList<>());
        q1.getAlternatives().add(new Alternative(UUID.randomUUID(), "Rio de Janeiro", false));
        q1.getAlternatives().add(new Alternative(UUID.randomUUID(), "Brasília", true));
        q1.getAlternatives().add(new Alternative(UUID.randomUUID(), "São Paulo", false));

        Question q2 = new Question(UUID.randomUUID(), "2 + 2 = ?", new ArrayList<>());
        q2.getAlternatives().add(new Alternative(UUID.randomUUID(), "3", false));
        q2.getAlternatives().add(new Alternative(UUID.randomUUID(), "4", true));
        q2.getAlternatives().add(new Alternative(UUID.randomUUID(), "5", false));

        quiz.getQuestions().addAll(List.of(q1, q2));
    }

    // ===== Quiz =====
    public Quiz getQuiz() {
        return quiz;
    }

    // ===== Players (List) =====
    public Player addPlayer(String name) {
        // Player(String name) já define id, score=0 e active=true
        Player p = new Player(name == null ? "Guest" : name.trim());
        quiz.addPlayer(p);
        return p;
    }

    public Optional<Player> findPlayer(UUID id) {
        return quiz.getPlayers()
                .stream()
                .filter(pl -> Objects.equals(pl.getId(), id))
                .findFirst();
    }

    public void markInactive(UUID id) {
        findPlayer(id).ifPresent(p -> p.setActive(false));
    }

    // ===== SSE holders =====
    public List<SseEmitter> getAdminEmitters() { return adminEmitters; }
    public Map<UUID, SseEmitter> getPlayerEmitters() { return playerEmitters; }

    // Helpers (opcionais, deixam SseHub mais limpo)
    public void addAdminEmitter(SseEmitter em) { adminEmitters.add(em); }
    public void removeAdminEmitter(SseEmitter em) { adminEmitters.remove(em); }

    public void putPlayerEmitter(UUID id, SseEmitter em) { playerEmitters.put(id, em); }
    public SseEmitter removePlayerEmitter(UUID id) { return playerEmitters.remove(id); }
}
