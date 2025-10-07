package br.com.fiap.brainup.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

/**
 * DTO: StartResponse
 * -------------------------------
 * Representa a resposta do endpoint POST /start,
 * contendo o identificador único do jogador criado.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartResponse {

    /** Identificador único do jogador criado */
    private UUID playerId;

}
