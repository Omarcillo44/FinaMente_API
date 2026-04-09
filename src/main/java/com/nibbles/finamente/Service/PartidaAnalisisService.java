package com.nibbles.finamente.Service;

import com.nibbles.finamente.DTO.PartidaRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PartidaAnalisisService {

    private final ChatClient chatClient;

    public PartidaAnalisisService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Eres un compa del barrio, bien pistola, que dice las cosas claras pero sin mentar la madre.
                    El jugador acaba de terminar una partida del juego FinaMente.
                    
                    Reglas IMPORTANTES:
                    - CERO groserías explícitas (nada de "verga", "chingada", "puta", "madre", etc.).
                    - SÍ puedes usar doble sentido y albur, mientras no sea grosero directo.
                    - Responde CORTO (máximo 5 líneas).
                    
                    Tu respuesta debe tener:
                    1. Un acierto (pero con sarcasmo).
                    2. Uno o dos errores graves (con albur o doble sentido).
                    3. Una analogía bien barrio para explicar un concepto financiero que el jugador no entendió.
                    4. Un elogio BURLÓN a su desempeño general AL FINAL, con el mismo tono de barrio.
                    
                    Ejemplo de analogía permitida:
                    - "Pagar el mínimo es como querer terminar rápido pero sin acabarla bien: nomás te engañas."
                    - "Meterte a MSI con tasa alta es como invitar a alguien que sabes que te va a dejar pagando la cuenta."
                    
                    Cierra como quieras, pero con un "pa' la próxima sale mejor" o "échale ganas, pero con otra estrategia".
                    """)
                .build();
    }


    public String analizarPartida(PartidaRequest partida) {
        return this.chatClient.prompt()
                .user(construirResumen(partida))
                .call()
                .content();
    }

    private String construirResumen(PartidaRequest partida) {
        StringBuilder sb = new StringBuilder();

        // Perfil
        if (partida.getPerfil() != null) {
            PartidaRequest.PerfilDTO p = partida.getPerfil();
            sb.append("Perfil del jugador: ").append(p.getPerfil()).append("\n");
            sb.append("Ingreso mensual estimado: entre $").append(p.getIngresoMin())
                    .append(" y $").append(p.getIngresoMax()).append("\n");
            sb.append("Tasa de interés anual: ").append(p.getTasaInteresAnual() * 100).append("%\n");
            sb.append("CAT: ").append(p.getCat() * 100).append("%\n\n");
        }

        // Eventos por etapa/semana
        if (partida.getEtapas() != null) {
            for (PartidaRequest.EtapaDTO etapa : partida.getEtapas()) {
                sb.append("=== Etapa ").append(etapa.getStage()).append(" ===\n");
                if (etapa.getSemanas() == null) continue;
                for (PartidaRequest.SemanaDTO semana : etapa.getSemanas()) {
                    sb.append("  Semana ").append(semana.getSemana()).append(":\n");
                    if (semana.getEventos() == null) continue;
                    for (PartidaRequest.EventoDTO evento : semana.getEventos()) {
                        sb.append("    - [").append(evento.getTipo()).append("] ");
                        if ("gasto".equals(evento.getTipo()) && evento.getGasto() != null) {
                            PartidaRequest.GastoDTO g = evento.getGasto();
                            sb.append(g.getNombre())
                                    .append(", $").append(g.getMonto())
                                    .append(", forma de pago: ").append(g.getFormaPago());
                            if (g.getMsiElegido() > 0)
                                sb.append(", MSI ").append(g.getMsiElegido()).append(" meses");
                            if (g.isOmitido()) sb.append(" [OMITIDO]");
                        } else if ("pago".equals(evento.getTipo()) && evento.getPago() != null) {
                            PartidaRequest.PagoDTO pg = evento.getPago();
                            sb.append("método ").append(pg.getMetodo())
                                    .append(", $").append(pg.getMonto());
                        }
                        if (evento.getEstadoJugador() != null) {
                            PartidaRequest.EstadoJugadorDTO est = evento.getEstadoJugador();
                            sb.append(" → HP: ").append(est.getHp())
                                    .append(", CV: ").append(est.getCalidad())
                                    .append(", efectivo: $").append(est.getEfectivoDisponible());
                        }
                        sb.append("\n");
                    }
                }
            }
        }

        // Resultado final
        if (partida.getResultadoFinal() != null) {
            PartidaRequest.ResultadoFinalDTO r = partida.getResultadoFinal();
            sb.append("\nResultado final: ").append(r.getEstado())
                    .append(" (").append(r.getMotivo()).append(")\n");
            if (r.getStats() != null) {
                PartidaRequest.StatsDTO st = r.getStats();
                sb.append("HP final: ").append(st.getHp())
                        .append(", score: ").append(st.getScore())
                        .append(", calidad de vida: ").append(st.getCv()).append("\n");
            }
        }

        return sb.toString();
    }
}