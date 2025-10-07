package br.com.fiap.brainup.model;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {
    private UUID id;
    private List<Question> questions = new ArrayList<>();
    private List<Player> players = new ArrayList<>();

    // Método exigido no diagrama
    public void addPlayer(Player player) {
        this.players.add(player);
    }
}
