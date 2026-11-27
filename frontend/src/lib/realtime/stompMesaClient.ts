import { Client, type IMessage, type StompSubscription } from "@stomp/stompjs";
import { WS_BASE_URL } from "@/lib/api/httpClient";

export type EstadoConexionWs = "CONECTANDO" | "CONECTADO" | "DESCONECTADO" | "ERROR";

export interface StompMesaCallbacks {
  readonly onEstadoConexion: (estado: EstadoConexionWs) => void;
  readonly onEventoMesa: (payload: string) => void;
  readonly onErrorComando?: (payload: string) => void;
}

/**
 * Adaptador WebSocket STOMP 1.2 (ADR-07).
 * Se suscribe al canal público de eventos de la mesa (/topic/mesas/{idPartida}) y a la cola
 * de errores (/user/queue/errores) para disparar sincronización en tiempo real.
 */
export class StompMesaClient {
  private client: Client | null = null;
  private subscriptions: StompSubscription[] = [];

  conectar(idPartida: string, callbacks: StompMesaCallbacks): void {
    this.desconectar();
    callbacks.onEstadoConexion("CONECTANDO");

    const client = new Client({
      brokerURL: WS_BASE_URL,
      reconnectDelay: 3500,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        callbacks.onEstadoConexion("CONECTADO");
        this.subscriptions = [
          client.subscribe(`/topic/mesas/${idPartida}`, (msg: IMessage) => {
            callbacks.onEventoMesa(msg.body);
          }),
          client.subscribe("/user/queue/errores", (msg: IMessage) => {
            callbacks.onErrorComando?.(msg.body);
          }),
        ];
      },
      onDisconnect: () => {
        callbacks.onEstadoConexion("DESCONECTADO");
      },
      onStompError: () => {
        callbacks.onEstadoConexion("ERROR");
      },
      onWebSocketClose: () => {
        callbacks.onEstadoConexion("DESCONECTADO");
      },
      onWebSocketError: () => {
        callbacks.onEstadoConexion("ERROR");
      },
    });

    this.client = client;
    client.activate();
  }

  desconectar(): void {
    this.subscriptions.forEach((sub) => {
      try {
        sub.unsubscribe();
      } catch {
        // Ignora errores de limpieza en desconexiones cerradas
      }
    });
    this.subscriptions = [];

    if (this.client) {
      const current = this.client;
      this.client = null;
      void current.deactivate();
    }
  }
}
