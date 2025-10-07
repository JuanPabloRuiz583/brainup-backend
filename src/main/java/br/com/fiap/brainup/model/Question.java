package br.com.fiap.brainup.model;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {
    private UUID id;
    private String text;
    private List<Alternative> alternatives = new ArrayList<>();
}
