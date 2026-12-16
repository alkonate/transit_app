package com.transit.engine;

import com.transit.agent.Bus;
import com.transit.agent.Customer;
import com.transit.agent.CustomerView;
import com.transit.agent.Uber;
import com.transit.agent.VehicleView;
import com.transit.metrics.Metrics;
import com.transit.model.Time;
import com.transit.trip.BusRide;
import com.transit.trip.UberRide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.transit.agent.CustomerView.Mode.BUS;

/**
 * État immuable du monde, publié par le moteur après chaque tick.
 * L'interface ne lit que des snapshots : elle ne voit donc jamais un monde à moitié mis à jour.
 *
 * @param waiting          les clients qui attendent un bus ou un Uber
 * @param waitingByLine    numéro de ligne → nombre de clients qui attendent un bus (0 si personne)
 * @param recentEvents     les derniers événements de la simulation (Q11)
 * @param publishedAtNanos {@link System#nanoTime()} au moment de la publication
 * @param tickPeriodNanos  durée actuelle d'un tick (plus courte en avance rapide)
 */
public record Snapshot(long tick, List<VehicleView> vehicles, List<CustomerView> waiting,
                       Map<Integer, Integer> waitingByLine, Stats stats, List<EventLog.Event> recentEvents,
                       long publishedAtNanos, long tickPeriodNanos) {

    public Snapshot {
        vehicles = List.copyOf(vehicles);
        waiting = List.copyOf(waiting);
        waitingByLine = Map.copyOf(waitingByLine);
        recentEvents = List.copyOf(recentEvents);
    }

    /** Constructeur à 6 arguments conservé pour la compatibilité des tests existants. */
    public Snapshot(long tick, List<VehicleView> vehicles, List<CustomerView> waiting,
                    Stats stats, long publishedAtNanos, long tickPeriodNanos) {
        this(tick, vehicles, waiting, Map.of(), stats, List.of(), publishedAtNanos, tickPeriodNanos);
    }

    /** Constructeur à 7 arguments conservé pour la compatibilité avec Q2. */
    public Snapshot(long tick, List<VehicleView> vehicles, List<CustomerView> waiting,
                    Map<Integer, Integer> waitingByLine, Stats stats,
                    long publishedAtNanos, long tickPeriodNanos) {
        this(tick, vehicles, waiting, waitingByLine, stats, List.of(), publishedAtNanos, tickPeriodNanos);
    }

    /** Prend la photo du monde à la fin d'un tick (version sans événements pour compatibilité). */
    static Snapshot capture(long tick, List<Bus> buses, List<Uber> ubers, List<Customer> customers,
                            Metrics metrics, long tickPeriodNanos) {
        return capture(tick, buses, ubers, customers, metrics, List.of(), tickPeriodNanos);
    }

    /** Prend la photo du monde à la fin d'un tick. Thread du moteur seulement. */
    static Snapshot capture(long tick, List<Bus> buses, List<Uber> ubers, List<Customer> customers,
                            Metrics metrics, List<EventLog.Event> recentEvents, long tickPeriodNanos) {
        List<VehicleView> vehicles = new ArrayList<>(buses.size() + ubers.size());
        buses.forEach(b -> vehicles.add(b.view()));
        ubers.forEach(u -> vehicles.add(u.view()));

        List<CustomerView> waiting = new ArrayList<>();
        long inTransit = 0;
        // FAIT Q2 (★) : compter les clients en attente par ligne (Map<Integer, Integer>) — voir docs/QUESTIONS.md
        Map<Integer, Integer> waitingByLine = new HashMap<>();
        buses.forEach(bus -> waitingByLine.put(bus.line().number(), 0));
        for (Customer c : customers) {
            if (c.isWaiting()) {
                var cv = view(c);
                waiting.add(cv);
                if (cv.mode() == BUS) {
                    waitingByLine.merge(cv.line(), 1, Integer::sum);
                }
            } else if (c.state() == Customer.State.IN_TRANSIT) {
                inTransit++;
            }
        }
        // TODO Q3 (★) : taux d'occupation moyen des bus et bus le plus chargé — voir docs/QUESTIONS.md
        int fullBuses = (int) buses.stream().filter(Bus::isFull).count();
        // FAIT Q1 : Ajout de metrics.longestWaitMinutes() dans les stats du snapshot
        Stats stats = new Stats(metrics.spawned(), customers.size() - inTransit, inTransit, metrics.delivered(),
                metrics.transfers(), metrics.averageWaitMinutes(), metrics.longestWaitMinutes(),
                metrics.averageTripMinutes(), fullBuses, metrics.busFares(), metrics.busRevenueCents(),
                metrics.uberFares(), metrics.uberRevenueCents(), metrics.averageTripPriceCents());

        return new Snapshot(tick, vehicles, waiting, waitingByLine, stats, recentEvents, System.nanoTime(), tickPeriodNanos);
    }

    private static CustomerView view(Customer c) {
        return switch (c.currentRide()) {
            case BusRide ride -> new CustomerView(c.id(), ride.from(), BUS, ride.line(), c.waitingSince());
            case UberRide ride -> new CustomerView(c.id(), ride.from(), CustomerView.Mode.UBER, 0, c.waitingSince());
        };
    }

    public long simulatedMinutes() {
        return tick / Time.TICKS_PER_SIM_MINUTE;
    }

    /** Les chiffres du tableau de bord à la fin du tick. Les durées sont en minutes simulées. */
    // FAIT Q1 : Ajout du champ longestWaitMinutes dans Stats
    public record Stats(long spawned, long waiting, long inTransit, long delivered, long transfers,
                        double averageWaitMinutes, double longestWaitMinutes, double averageTripMinutes,
                        int fullBuses, long busFares, long busRevenueCents, long uberFares,
                        long uberRevenueCents, double averageTripPriceCents) {
    }
}
