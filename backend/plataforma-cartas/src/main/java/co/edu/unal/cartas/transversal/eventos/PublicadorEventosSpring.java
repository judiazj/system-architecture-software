package co.edu.unal.cartas.transversal.eventos;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Adaptador Spring Modulith / ApplicationEventPublisher para eventos de dominio (ADR-05). */
@Component
public final class PublicadorEventosSpring implements IDomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public PublicadorEventosSpring(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publicar(EventoDominio evento) {
        publisher.publishEvent(evento);
    }
}
