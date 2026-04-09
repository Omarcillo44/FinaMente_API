package com.nibbles.finamente.Controller;

import com.nibbles.finamente.DTO.PartidaRequest;
import com.nibbles.finamente.Service.PartidaAnalisisService;
import com.nibbles.finamente.entity.PartidaDocument;
import com.nibbles.finamente.repository.PartidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/partida")
@RequiredArgsConstructor
public class PartidaController {

    private final PartidaAnalisisService analisisService;
    private final PartidaRepository partidaRepository;

    /**
     * Recibe el JSON completo de una partida terminada, lo guarda en MongoDB
     * y devuelve la opinión de OpenAI sobre el desempeño del jugador.
     *
     * POST /partida/analizar
     * Body: { perfil: {...}, etapas: [...], resultadoFinal: {...} }
     */
    @PostMapping("/analizar")
    public ResponseEntity<Map<String, String>> analizarPartida(@RequestBody PartidaRequest partida) {

        // 1. Obtener feedback de OpenAI
        String feedback = analisisService.analizarPartida(partida);

        // 2. Persistir partida + feedback en MongoDB
        PartidaDocument documento = new PartidaDocument();
        documento.setPartida(partida);
        documento.setFeedbackIA(feedback);
        documento.setFechaRegistro(LocalDateTime.now());
        partidaRepository.save(documento);

        // 3. Responder con el feedback y el id generado por Mongo
        return ResponseEntity.ok(Map.of(
                "feedback", feedback
        ));
    }
}