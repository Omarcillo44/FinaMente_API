package com.nibbles.finamente.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PartidaRequest {

    private PerfilDTO perfil;
    private List<EtapaDTO> etapas;
    private ResultadoFinalDTO resultadoFinal;

    // ─── Perfil del jugador ───────────────────────────────────────────────────

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PerfilDTO {
        private String perfil;
        private double ingresoMin;
        private double ingresoMax;
        private double tasaInteresAnual;
        private double cat;
        private double comisionTardio;
        private double limiteRetiroPct;
        private double comisionRetiroPct;
    }

    // ─── Etapas ───────────────────────────────────────────────────────────────

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EtapaDTO {
        private int stage;
        private List<SemanaDTO> semanas;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SemanaDTO {
        private int semana;
        private List<EventoDTO> eventos;
    }

    // ─── Eventos (polimórficos: gasto | pago) ────────────────────────────────

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EventoDTO {
        private String tipo;          // "gasto" | "pago"
        private GastoDTO gasto;       // presente si tipo == "gasto"
        private PagoDTO pago;         // presente si tipo == "pago"
        private EstadoJugadorDTO estadoJugador;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GastoDTO {
        private String nombre;
        private double monto;
        private String formaPago;
        private int msiElegido;
        private String msiPeriodoActual;
        private boolean omitido;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PagoDTO {
        private String metodo;
        private double monto;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EstadoJugadorDTO {
        private double saldoTDC;
        private double creditoDisponible;
        private double efectivoDisponible;
        private int calidad;
        private double hp;
        private double pagoMinimo;
    }

    // ─── Resultado final ──────────────────────────────────────────────────────

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResultadoFinalDTO {
        private String estado;
        private String motivo;
        private StatsDTO stats;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StatsDTO {
        private double hp;
        private int score;
        private int cv;
        private double pagoMinimo;
        private double pagoNoIntereses;
        private double nuevoIngreso;
    }
}