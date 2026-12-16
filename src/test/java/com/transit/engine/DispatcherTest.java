package com.transit.engine;

import com.transit.agent.BusStops;
import com.transit.agent.Customer;
import com.transit.agent.Uber;
import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DispatcherTest {

    private static final Fares FARES = new Fares(350, 300, 60);

    /** Remplace UberTest.aFreeUberIgnoresCustomersAlreadyClaimed : c'est le dispatcher qui attribue (Q12). */
    @Test
    void aCustomerIsAssignedToExactlyOneUber() {
        CityMap map = TestMaps.street();
        Customer customer = new Customer(0, List.of(new UberRide(4, 0)), 0, new BusStops(), new Metrics(), FARES);
        Uber first = new Uber("U1", map, 3, new Random(1));
        Uber second = new Uber("U2", map, 3, new Random(2));

        new Dispatcher(map).assign(List.of(first, second), List.of(customer));

        assertNotEquals(first.isFree(), second.isFree()); // un seul des deux a le client
        assertEquals(Customer.State.ASSIGNED, customer.state());
    }
}