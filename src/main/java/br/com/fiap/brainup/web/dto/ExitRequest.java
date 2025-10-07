package br.com.fiap.brainup.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO: ExitRequest
 * ------------------------------------------
 * Representa a requisição para o endpoint POST /exit
 * Contém apenas o identificador do jogador (playerId)
 * que deseja sair do quiz.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExitRequest {

    /** Identificador único do jogador ativo */
    @NotNull(message = "O campo playerId é obrigatório")
    private UUID playerId;

}
