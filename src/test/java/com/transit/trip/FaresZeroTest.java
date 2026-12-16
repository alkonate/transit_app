package com.transit.trip;

import com.transit.model.Time;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FaresZeroTest {

    @Test
    void zeroFaresProduceZeroCostForBusAndUber() {
        // Préparer : tarifs à zéro (cas limite : transport gratuit)
        Fares freeFares = new Fares(0, 0, 0);

        // Agir : calcul du prix d'un trajet en bus et d'une course Uber de 15 minutes
        long busCost = freeFares.busTripCents();
        long uberCost = freeFares.uberRideCents(15L * Time.TICKS_PER_SIM_MINUTE);

        // Vérifier : les deux coûts valent exactement 0 cent
        assertEquals(0L, busCost);
        assertEquals(0L, uberCost);
    }
}