package com.nibbles.finamente.Controller;

import com.nibbles.finamente.DTO.ChatRequest;
import com.nibbles.finamente.Service.OpenAiService;
import com.nibbles.finamente.entity.respuestaOpenAI;
import com.nibbles.finamente.repository.respuestaOpenAIRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final OpenAiService openAiService;
    private final respuestaOpenAIRepository repository;  // ← Inyecta el repositorio

    @PostMapping("/chat")
    public ResponseEntity<String> chat(@RequestBody ChatRequest request) {

        // 1. Obtener respuesta de OpenAI
        String respuesta = openAiService.obtenerRespuesta(request.message());

        // 2. Crear entidad y guardar en MongoDB
        respuestaOpenAI respuestaEntity = new respuestaOpenAI();
        respuestaEntity.setRespuesta(respuesta);
        
        repository.save(respuestaEntity);  // ← Guarda en MongoDB

        // 3. Retornar la respuesta
        return ResponseEntity.ok(respuesta);
    }
}