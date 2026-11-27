package co.edu.unal.cartas.transversal.difusion;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TableEventBroadcaster: publica en STOMP (/user/{asiento}/queue/mesa y /topic/mesas/{id})
 * y retiene la última vista privada por asiento para consultas y pruebas (ADR-07, ESC-06).
 */
@Component
public final class TableEventBroadcaster implements ITableBroadcast {

    private final Map<String, String> ultimaVista = new ConcurrentHashMap<>();
    private final SimpMessagingTemplate messagingTemplate;

    public TableEventBroadcaster() {
        this.messagingTemplate = null;
    }

    @Autowired
    public TableEventBroadcaster(ObjectProvider<SimpMessagingTemplate> templateProvider) {
        this.messagingTemplate = templateProvider.getIfAvailable();
    }

    @Override
    public void enviarVista(UUID idPartida, int posicion, String vistaJson) {
        ultimaVista.put(clave(idPartida, posicion), vistaJson);
        if (messagingTemplate != null) {
            messagingTemplate.convertAndSendToUser(
                    idPartida + "-asiento-" + posicion,
                    "/queue/mesa",
                    vistaJson);
        }
    }

    @Override
    public void difundirEventoMesa(UUID idPartida, String eventoJson) {
        if (messagingTemplate != null) {
            messagingTemplate.convertAndSend("/topic/mesas/" + idPartida, eventoJson);
        }
    }

    @Override
    public Optional<String> ultimaVista(UUID idPartida, int posicion) {
        return Optional.ofNullable(ultimaVista.get(clave(idPartida, posicion)));
    }

    private static String clave(UUID idPartida, int posicion) {
        return idPartida + "/" + posicion;
    }
}
