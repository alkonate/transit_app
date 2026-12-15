package com.transit.agent;

import com.transit.trip.UberRide;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Les clients qui attendent un Uber pendant ce tick et que personne n'a encore réservés.
 *
 * <p>Reconstruit par le thread du moteur avant la phase parallèle des Uber, puis seulement lu. Plusieurs
 * Uber peuvent voir le même client : {@link Customer#tryClaim()} décide qui l'obtient.
 */
public final class UberRequests {

    private List<Customer> open = List.of();
    // Q6 : File FIFO des demandes ordonnées par date d'arrivée
    private Deque<Customer> fifo = new ArrayDeque<>();

    // TODO Q6 (★★)  (FAIT Q6 ): stratégie « premier arrivé, premier servi » avec une file (ArrayDeque) — voir docs/QUESTIONS.md
    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        open = requests;

        // Q6 : Construction de la file FIFO triée selon waitingSince()
        List<Customer> ordered = new ArrayList<>(requests);
        ordered.sort(Comparator.comparingLong(Customer::waitingSince));
        Deque<Customer> nextFifo = new ArrayDeque<>();
        for (Customer c : ordered) {
            nextFifo.addLast(c);
        }
        fifo = nextFifo;
    }

    public List<Customer> open() {
        return open;
    }

    // Q6 : Retourne une copie de la file FIFO (tête = client qui attend depuis le plus longtemps)
    public Deque<Customer> fifo() {
        return new ArrayDeque<>(fifo);
    }
}
