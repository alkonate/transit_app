package com.transit.engine;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Journal des événements de la ville : les clients publient en parallèle (producteurs),
 * et le moteur vide la file à chaque tick sur son propre thread (consommateur unique).
 */
public final class EventLog {

    /** Nombre maximal d'événements conservés pour l'affichage. */
    public static final int MAX_RECENT = 10;

    /** Un événement horodaté produit pendant la simulation. */
    public record Event(long tick, String text) {
    }

    private final ConcurrentLinkedQueue<Event> queue = new ConcurrentLinkedQueue<>();
    private final Deque<Event> recent = new ArrayDeque<>(MAX_RECENT);

    /** Publie un événement depuis n'importe quel thread, sans verrou. */
    public void publish(Event event) {
        queue.offer(event);
    }

    /**
     * Vide la file entrante et met à jour les {@value #MAX_RECENT} derniers événements.
     * Appelé uniquement par le thread du moteur pendant la phase de bilan.
     */
    public void drain() {
        Event event;
        while ((event = queue.poll()) != null) {
            recent.addFirst(event);
            if (recent.size() > MAX_RECENT) {
                recent.removeLast();
            }
        }
    }

    /** Retourne une copie immuable des derniers événements, le plus récent en haut. */
    public List<Event> recent() {
        return List.copyOf(recent);
    }
}
