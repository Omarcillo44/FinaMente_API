package com.nibbles.finamente.DTO;

import java.util.List;

public record AssistantMessageResponse(List<Mensaje> data) {
    public record Mensaje(List<Contenido> content) {
        public record Contenido(Texto text) {
            public record Texto(String value) {}
        }
    }
}
