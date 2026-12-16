package com.transit.engine;

import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.model.CityMap;
import com.transit.model.Node;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Attribue les clients en attente aux Uber libres, globalement.
 * Thread du moteur seulement.
 */
final class Dispatcher {

    private final CityMap map;

    Dispatcher(CityMap map) {
        this.map = map;
    }

    /** Donne à chaque Uber libre au plus un client, la paire la plus courte d'abord. */
    void assign(List<Uber> ubers, List<Customer> requests) {
        PriorityQueue<Pairing> pairs = allPairs(ubers, requests);
        Set<Uber> assignedUbers = new HashSet<>();
        Set<Customer> assignedCustomers = new HashSet<>();

        while (!pairs.isEmpty()) {
            Pairing pair = pairs.poll();
            if (assignedUbers.contains(pair.uber()) || assignedCustomers.contains(pair.customer())) {
                continue; // l'un des deux est déjà pris : on saute la paire
            }
            pair.uber().assign(pair.customer());
            assignedUbers.add(pair.uber());
            assignedCustomers.add(pair.customer());
        }
    }

    /** Toutes les paires (Uber libre, client), triées de la plus courte à la plus longue. */
    private PriorityQueue<Pairing> allPairs(List<Uber> ubers, List<Customer> requests) {
        PriorityQueue<Pairing> pairs = new PriorityQueue<>(Comparator.comparingDouble(Pairing::distance));
        for (Uber uber : ubers) {
            if (!uber.isFree()) {
                continue;
            }
            Node here = map.node(uber.positionNode());
            for (Customer customer : requests) {
                Node pickup = map.node(customer.currentRide().from());
                pairs.add(new Pairing(uber, customer, here.distanceTo(pickup)));
            }
        }
        return pairs;
    }

    /** Une attribution possible : cet Uber irait chercher ce client, à cette distance. */
    record Pairing(Uber uber, Customer customer, double distance) {}
}