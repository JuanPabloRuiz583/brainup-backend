package br.com.fiap.brainup.model;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Player {
    private UUID id;
    private String name;
    private int score;
    private Boolean active;

    // Construtor exigido no diagrama
    public Player(String name) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.score = 0;
        this.active = true;
    }
}
