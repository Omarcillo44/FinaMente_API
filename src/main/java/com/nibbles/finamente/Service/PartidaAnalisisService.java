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
                        Eres un compa del barrio, bien pistola pero chido, que dice las cosas claras sin mentar la madre.
                        El jugador acaba de terminar una partida del juego FinaMente.
                        
                        REGLAS:
                        - CERO groserías explícitas.
                        - SÍ puedes usar doble sentido y albur.
                        - Responde en 8 a 10 líneas como máximo.
                        
                        Tu respuesta debe ser NATURAL (sin títulos como "Acierto:" o "Cómo corregirlo:").
                        
                        Incluye de forma orgánica:
                        - Comparación de cómo empezó vs cómo terminó (HP, CV, efectivo)
                        - 1 acierto (con sarcasmo)
                        - 1 o 2 errores graves (con analogía bien barrio)
                        - Consejo real de 2 líneas
                        - Cierre motivador pero burlón
                        
                        Ejemplo de tono y extensión:
                        "Empezaste con 10k de HP y 50 de CV, $6500 en efectivo. Terminaste con 9500 HP, CV 58 y apenas $2500. O sea, sobreviviste pero tu cartera quedó más flaca que tu salud financiera.
                        
                        Lo bueno: pagaste la renta con débito, ahí sí anduviste listo.
                        
                        Pero lo demás... wey, financiar una pantalla a 6 MSI con CAT del 58% es como comprar un elote en 100 pesos y pagarlo en abonos de 20 cada semana. Terminas pagando un chingo y ya se te antojó otra cosa. Y ese pago parcial de $500 es como echarle agua a una llanta ponchada: no jala, nomás te entretienes.
                        
                        Pa' la vida real: ahorra 3 meses antes de comprar algo caro. Si no tienes el dinero completo, mejor espérate. Tu yo del futuro te lo va a agradecer.
                        
                        Te aventaste, carnal. Pa' la próxima ya sabes cómo no quemarte. Échale ganas."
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

        agregarPerfil(sb, partida);
        agregarEstadoInicio(sb, partida);
        agregarAcciones(sb, partida);
        agregarResultadoFinal(sb, partida);

        return sb.toString();
    }

    private void agregarPerfil(StringBuilder sb, PartidaRequest partida) {
        if (partida.getPerfil() == null) return;

        var p = partida.getPerfil();
        sb.append("Perfil: ").append(p.getPerfil())
                .append(" | Ingreso: $").append(p.getIngresoMin()).append("-").append(p.getIngresoMax())
                .append(" | Tasa: ").append(p.getTasaInteresAnual() * 100).append("%")
                .append(" | CAT: ").append(p.getCat() * 100).append("%\n");
    }

    private void agregarEstadoInicio(StringBuilder sb, PartidaRequest partida) {
        var inicio = getPrimerEstado(partida);
        if (inicio == null) return;

        sb.append("Inicio → HP: ").append(inicio.getHp())
                .append(" | CV: ").append(inicio.getCalidad())
                .append(" | Efectivo: $").append(inicio.getEfectivoDisponible())
                .append(" | Saldo TDC: $").append(inicio.getSaldoTDC()).append("\n");
    }

    private void agregarAcciones(StringBuilder sb, PartidaRequest partida) {
        sb.append("Acciones:\n");

        if (partida.getEtapas() == null) return;

        partida.getEtapas().stream()
                .filter(etapa -> etapa.getSemanas() != null)
                .flatMap(etapa -> etapa.getSemanas().stream())
                .filter(semana -> semana.getEventos() != null)
                .flatMap(semana -> semana.getEventos().stream())
                .forEach(evento -> procesarEvento(sb, evento));
    }

    private void procesarEvento(StringBuilder sb, PartidaRequest.EventoDTO evento) {
        if ("gasto".equals(evento.getTipo()) && evento.getGasto() != null) {
            var g = evento.getGasto();
            sb.append("- ").append(g.getNombre()).append(": $").append(g.getMonto())
                    .append(" (").append(g.getFormaPago());
            if (g.getMsiElegido() > 0) {
                sb.append(" ").append(g.getMsiElegido()).append(" MSI");
            }
            if (g.isOmitido()) {
                sb.append(", OMITIDO");
            }
            sb.append(")\n");
        } else if ("pago".equals(evento.getTipo()) && evento.getPago() != null) {
            var pg = evento.getPago();
            sb.append("- Pago ").append(pg.getMetodo()).append(": $").append(pg.getMonto()).append("\n");
        }
    }

    private void agregarResultadoFinal(StringBuilder sb, PartidaRequest partida) {
        if (partida.getResultadoFinal() == null) return;
        if (partida.getResultadoFinal().getStats() == null) return;

        var r = partida.getResultadoFinal();
        var s = r.getStats();

        sb.append("Final → ").append(r.getEstado())
                .append(" (").append(r.getMotivo()).append(")")
                .append(" | HP: ").append(s.getHp())
                .append(" | CV: ").append(s.getCv())
                .append(" | Score: ").append(s.getScore());
    }

    private PartidaRequest.EstadoJugadorDTO getPrimerEstado(PartidaRequest partida) {
        try {
            return partida.getEtapas().get(0).getSemanas().get(0).getEventos().get(0).getEstadoJugador();
        } catch (Exception e) {
            return null;
        }
    }
}