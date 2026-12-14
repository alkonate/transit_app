package com.transit.trip;

import com.transit.model.CityMap;
import com.transit.model.TestMaps;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Q7 : le cache des itinéraires renvoie les mêmes trajets qu'avant, sans relancer Dijkstra,
 * et mesure le gain sur {@value #CALLS} appels.
 */
class TripPlannerCacheTest {

    private static final int TRANSFER_MINUTES = 5;
    /** Nombre d'appels mesurés, comme le demande l'énoncé. */
    private static final int CALLS = 10_000;
    /** Appels de chauffe, pour que le JIT ait compilé le code avant la mesure. */
    private static final int WARMUP_CALLS = 2_000;
    /** Graine fixe : les mêmes paires d'arrêts à chaque exécution. */
    private static final long SEED = 42;
    private static final double NANOS_PER_MILLI = 1_000_000.0;

    @Test
    void secondCallReturnsTheCachedListWithoutRunningDijkstraAgain() {
        CityMap map = TestMaps.defaultCity();
        TripPlanner planner = new TripPlanner(map, TRANSFER_MINUTES);
        int[] pair = randomPairs(map, 1).getFirst();

        List<BusRide> first = planner.planByBus(pair[0], pair[1]);
        List<BusRide> second = planner.planByBus(pair[0], pair[1]);

        assertSame(first, second); // même objet : il sort du cache, Dijkstra n'a pas été relancé
    }

    @Test
    void cacheGivesTheSameTripsAsDijkstraAndMeasuresTheGain() {
        CityMap map = TestMaps.defaultCity();
        TripPlanner planner = new TripPlanner(map, TRANSFER_MINUTES);
        List<int[]> pairs = randomPairs(map, CALLS);

        for (int[] p : pairs) {
            assertEquals(planner.findRides(p[0], p[1]), planner.planByBus(p[0], p[1]), p[0] + " -> " + p[1]);
        }

        warmUp(map, pairs);
        long withoutCache = timeWithoutCache(new TripPlanner(map, TRANSFER_MINUTES), pairs);
        TripPlanner cached = new TripPlanner(map, TRANSFER_MINUTES);
        long withEmptyCache = timeWithCache(cached, pairs);
        long withFullCache = timeWithCache(cached, pairs);

        System.out.printf("[Q7] %d appels : sans cache %.1f ms ; cache vide au départ %.1f ms ; cache déjà rempli %.2f ms%n",
                CALLS, withoutCache / NANOS_PER_MILLI, withEmptyCache / NANOS_PER_MILLI, withFullCache / NANOS_PER_MILLI);
    }

    /** Avant : Dijkstra à chaque appel. */
    private static long timeWithoutCache(TripPlanner planner, List<int[]> pairs) {
        long start = System.nanoTime();
        for (int[] p : pairs) {
            planner.findRides(p[0], p[1]);
        }
        return System.nanoTime() - start;
    }

    /**
     * Après : appelé une première fois avec un cache vide (il se remplit pendant la mesure),
     * puis une seconde fois avec le même planificateur, dont le cache est alors rempli.
     */
    private static long timeWithCache(TripPlanner planner, List<int[]> pairs) {
        long start = System.nanoTime();
        for (int[] p : pairs) {
            planner.planByBus(p[0], p[1]);
        }
        return System.nanoTime() - start;
    }

    private static void warmUp(CityMap map, List<int[]> pairs) {
        TripPlanner planner = new TripPlanner(map, TRANSFER_MINUTES);
        for (int[] p : pairs.subList(0, WARMUP_CALLS)) {
            planner.findRides(p[0], p[1]);
            planner.planByBus(p[0], p[1]);
        }
    }

    /** Des paires (départ, arrivée) d'arrêts distincts tirées au hasard, comme le fait CustomerSpawner. */
    private static List<int[]> randomPairs(CityMap map, int count) {
        List<Integer> stops = map.intersectionIds().stream().filter(map::isStop).toList();
        Random random = new Random(SEED);
        List<int[]> pairs = new ArrayList<>(count);
        while (pairs.size() < count) {
            int origin = stops.get(random.nextInt(stops.size()));
            int destination = stops.get(random.nextInt(stops.size()));
            if (origin != destination) {
                pairs.add(new int[] {origin, destination});
            }
        }
        return pairs;
    }
}
