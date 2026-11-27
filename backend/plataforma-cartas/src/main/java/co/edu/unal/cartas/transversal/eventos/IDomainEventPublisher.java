package co.edu.unal.cartas.transversal.eventos;

/** Puerto de publicación de eventos de dominio locales con outbox (ADR-05). */
public interface IDomainEventPublisher {

    void publicar(EventoDominio evento);
}
