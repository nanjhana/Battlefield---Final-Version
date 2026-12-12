package com.battleship.network;

import com.battleship.model.AttackResult;
import com.battleship.model.Coordinate;
import com.battleship.model.ShipType;
import java.io.Serializable;

public class NetworkMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        FLEET_READY,
        FIRE,
        ATTACK_RESULT,
        GAME_OVER,
        DISCONNECT
    }

    private final Type type;
    private final Coordinate coordinate;
    private final AttackResult outcome;
    private final ShipType sunkShipType;
    private final boolean allShipsSunk;

    public NetworkMessage(Type type) {
        this(type, null, null, null, false);
    }

    public NetworkMessage(Type type, Coordinate coordinate) {
        this(type, coordinate, null, null, false);
    }

    public NetworkMessage(Type type, Coordinate coordinate, AttackResult outcome,
                          ShipType sunkShipType, boolean allShipsSunk) {
        this.type = type;
        this.coordinate = coordinate;
        this.outcome = outcome;
        this.sunkShipType = sunkShipType;
        this.allShipsSunk = allShipsSunk;
    }

    public Type getType() { return type; }
    public Coordinate getCoordinate() { return coordinate; }
    public AttackResult getOutcome() { return outcome; }
    public ShipType getSunkShipType() { return sunkShipType; }
    public boolean isAllShipsSunk() { return allShipsSunk; }
}