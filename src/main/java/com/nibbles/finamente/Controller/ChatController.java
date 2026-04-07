package com.nibbles.finamente.Controller;

import com.nibbles.finamente.DTO.ChatRequest;
import com.nibbles.finamente.Service.OpenAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final OpenAiService openAiService;

    @PostMapping("/chat")
    public ResponseEntity<String> chat(@RequestBody ChatRequest request) {
        String respuesta = openAiService.obtenerRespuesta(request.message());
        return ResponseEntity.ok(respuesta);
    }
}