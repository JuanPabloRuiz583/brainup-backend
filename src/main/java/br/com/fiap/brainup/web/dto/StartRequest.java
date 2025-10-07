package br.com.fiap.brainup.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO: StartRequest
 * Representa a requisição para POST /start.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StartRequest {

    @NotBlank(message = "O campo playerName é obrigatório")
    @Size(max = 80, message = "playerName deve ter no máximo 80 caracteres")
    private String playerName;
}
