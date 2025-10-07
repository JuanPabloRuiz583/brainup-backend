package br.com.fiap.brainup.model;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alternative {
    private UUID id;
    private String text;
    private boolean correct;
}
