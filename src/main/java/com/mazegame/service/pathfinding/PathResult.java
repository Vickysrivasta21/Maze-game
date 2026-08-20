package com.mazegame.service.pathfinding;

import com.mazegame.model.Cell;

import java.util.List;

/**
 * Algorithm complete hone ke baad jo final results aate hain (rasta, total cost, time) 
 * unhe yeh record store karta hai.
 */
public record PathResult(
        List<Cell> path,
        List<Cell> visitedOrder,
        double totalCost,
        int nodesExpanded,
        double executionTimeMs,
        boolean pathFound
) {
    /**
     * Jab koi bhi rasta (path) nahi milta, tab yeh empty result banata hai.
     */
    public static PathResult noPath(List<Cell> visitedOrder, double executionTimeMs) {
        return new PathResult(
                List.of(), visitedOrder, 0.0,
                visitedOrder.size(), executionTimeMs, false
        );
    }
}
