package com.battleship.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Composition class managing all five ships belonging to a player.
 */
public class Fleet {

    private final List<Ship> ships;
    private final Map<ShipType, Ship> shipsByType;

    public Fleet() {
        this.ships = new ArrayList<>();
        this.shipsByType = new EnumMap<>(ShipType.class);
        for (ShipType type : ShipType.values()) {
            Ship ship = new Ship(type);
            ships.add(ship);
            shipsByType.put(type, ship);
        }
    }

    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    public Ship getShip(ShipType type) {
        return shipsByType.get(type);
    }

    public boolean isAllPlaced() {
        for (Ship ship : ships) {
            if (!ship.isPlaced()) {
                return false;
            }
        }
        return true;
    }

    public boolean isAllSunk() {
        if (!isAllPlaced()) {
            return false;
        }
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }
        return true;
    }

    public int getRemainingShipCount() {
        int remaining = 0;
        for (Ship ship : ships) {
            if (ship.isPlaced() && !ship.isSunk()) {
                remaining++;
            }
        }
        return remaining;
    }

    public int getSunkShipCount() {
        int sunk = 0;
        for (Ship ship : ships) {
            if (ship.isSunk()) {
                sunk++;
            }
        }
        return sunk;
    }

    public List<Ship> getRemainingShips() {
        List<Ship> remaining = new ArrayList<>();
        for (Ship ship : ships) {
            if (ship.isPlaced() && !ship.isSunk()) {
                remaining.add(ship);
            }
        }
        return remaining;
    }

    public void reset() {
        for (Ship ship : ships) {
            ship.reset();
        }
    }
}
