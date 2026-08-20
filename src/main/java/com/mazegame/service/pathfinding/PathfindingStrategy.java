package com.mazegame.service.pathfinding;

import com.mazegame.model.Cell;
import com.mazegame.model.Grid;

/**
 * Sabhi pathfinding algorithms ke liye blueprint interface.
 * Jo bhi isko use karega usko visited cells ki list aur calculation ka PathResult dena hoga.
 */
public interface PathfindingStrategy {

    /**
     * Diye gaye grid par algorithm ko run karta hai start se goal tak.
     */
    PathResult execute(Grid grid, Cell start, Cell goal);

    /**
     * Algorithm ka naam return karta hai jo UI par dikhega.
     */
    String getName();
}
