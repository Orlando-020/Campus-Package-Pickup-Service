package com.campus.runner.enums;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void onlyConfiguredTransitionsShouldBeAllowed() {
        Map<OrderStatus, Set<OrderStatus>> allowed = new EnumMap<>(OrderStatus.class);
        allowed.put(OrderStatus.PENDING, EnumSet.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED));
        allowed.put(OrderStatus.ACCEPTED, EnumSet.of(OrderStatus.DELIVERING, OrderStatus.CANCELLED));
        allowed.put(OrderStatus.DELIVERING, EnumSet.of(OrderStatus.DONE));
        allowed.put(OrderStatus.DONE, EnumSet.of(OrderStatus.REVIEWED));

        for (OrderStatus from : OrderStatus.values()) {
            for (OrderStatus to : OrderStatus.values()) {
                boolean expected = allowed.getOrDefault(from, EnumSet.noneOf(OrderStatus.class)).contains(to);
                assertThat(OrderStatus.canTransfer(from, to))
                        .as("%s -> %s", from, to)
                        .isEqualTo(expected);
            }
        }
    }

    @Test
    void deliveringAndFinishedOrdersCannotBeCancelled() {
        assertThat(OrderStatus.canTransfer(OrderStatus.DELIVERING, OrderStatus.CANCELLED)).isFalse();
        assertThat(OrderStatus.canTransfer(OrderStatus.DONE, OrderStatus.CANCELLED)).isFalse();
        assertThat(OrderStatus.canTransfer(OrderStatus.REVIEWED, OrderStatus.CANCELLED)).isFalse();
        assertThat(OrderStatus.canTransfer(OrderStatus.CANCELLED, OrderStatus.PENDING)).isFalse();
    }

    @Test
    void nullStatusShouldNotBeTransferable() {
        assertThat(OrderStatus.canTransfer(null, OrderStatus.ACCEPTED)).isFalse();
        assertThat(OrderStatus.canTransfer(OrderStatus.PENDING, null)).isFalse();
        assertThat(OrderStatus.canTransfer(null, null)).isFalse();
    }
}
