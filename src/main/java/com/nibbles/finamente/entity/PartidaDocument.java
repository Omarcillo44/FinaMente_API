package com.nibbles.finamente.entity;

import com.nibbles.finamente.DTO.PartidaRequest;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "partidas")
public class PartidaDocument {

    @Id
    private String id;

    /** JSON original de la partida tal como llega del motor */
    private PartidaRequest partida;

    /** Opinión generada por OpenAI sobre el desempeño del jugador */
    private String feedbackIA;

    private LocalDateTime fechaRegistro;
}