package com.dsa.maze.game;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.analytics.ComparisonService;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerControllerTest {

    @Test
    void movesThroughWalkableCellsBlocksWallsAndAccumulatesTerrainCost() {
        Grid grid = new Grid(4, 4);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(0, 3));
        grid.setType(new Position(0, 0), CellType.WATER);
        grid.setType(new Position(0, 1), CellType.MUD);
        grid.setType(new Position(0, 2), CellType.WATER);
        grid.setType(new Position(1, 0), CellType.WALL);

        PlayerController controller = new PlayerController();
        controller.start(grid, false);

        assertTrue(controller.isActive());
        assertFalse(controller.isGoalReached());
        assertEquals(0, controller.getTotalCost());
        assertEquals(0, controller.getSteps());

        assertFalse(controller.move(PlayerController.Direction.UP));
        assertFalse(controller.move(PlayerController.Direction.LEFT));
        assertFalse(controller.move(PlayerController.Direction.DOWN));

        assertTrue(controller.move(PlayerController.Direction.RIGHT));
        assertEquals(new Position(0, 1), controller.getCurrentPosition());
        assertEquals(3, controller.getTotalCost());

        assertTrue(controller.move(PlayerController.Direction.RIGHT));
        assertEquals(new Position(0, 2), controller.getCurrentPosition());
        assertEquals(8, controller.getTotalCost());

        assertTrue(controller.move(PlayerController.Direction.RIGHT));
        assertEquals(new Position(0, 3), controller.getCurrentPosition());
        assertEquals(9, controller.getTotalCost());
        assertEquals(3, controller.getSteps());
        assertTrue(controller.isGoalReached());
        assertFalse(controller.isActive());
        assertEquals(4, controller.getTrail().size());

        assertFalse(controller.move(PlayerController.Direction.LEFT));
    }

    @Test
    void fogOfWarRevealsRadiusTwoCumulatively() {
        Grid grid = new Grid(7, 7);
        grid.setStart(new Position(3, 3));
        grid.setGoal(new Position(6, 6));

        PlayerController controller = new PlayerController();
        controller.start(grid, true);

        assertTrue(controller.isFogEnabled());
        assertEquals(PlayerController.DEFAULT_FOG_RADIUS, controller.getFogRadius());
        Set<Position> initialRevealed = controller.getRevealedCells();
        assertEquals(25, initialRevealed.size());
        assertTrue(initialRevealed.contains(new Position(1, 1)));
        assertTrue(initialRevealed.contains(new Position(5, 5)));
        assertFalse(initialRevealed.contains(new Position(0, 3)));
        assertFalse(initialRevealed.contains(new Position(6, 6)));

        assertTrue(controller.move(PlayerController.Direction.RIGHT));
        Set<Position> afterMove = controller.getRevealedCells();
        assertTrue(afterMove.contains(new Position(3, 6)));
        assertTrue(afterMove.contains(new Position(1, 1)));
        assertEquals(30, afterMove.size());
    }

    @Test
    void engineManualPlayComparesWithDijkstraOnGoalAndSupportsFogToggle() {
        Grid grid = new Grid(3, 3);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(0, 2));
        grid.setType(new Position(0, 1), CellType.WATER);

        GameEngine engine = new GameEngine(grid, new ComparisonService(0, 1));
        AtomicReference<SolverResult> optimalRef = new AtomicReference<>();
        engine.addListener(new GameListener() {
            @Override
            public void onGridChanged(Grid updated) {
            }

            @Override
            public void onStateChanged(GameState state) {
            }

            @Override
            public void onResult(SolverResult result) {
                optimalRef.set(result);
            }

            @Override
            public void onComparison(ComparisonResult result) {
            }
        });

        assertTrue(engine.startPlaying(true));
        assertEquals(GameState.PLAYING, engine.getState());
        assertFalse(engine.canEditGrid());
        assertNotNull(engine.getRevealedCells());

        engine.setFogOfWarEnabled(false);
        assertNull(engine.getRevealedCells());
        engine.setFogOfWarEnabled(true);
        assertNotNull(engine.getRevealedCells());

        assertTrue(engine.movePlayer(PlayerController.Direction.RIGHT));
        assertEquals(GameState.PLAYING, engine.getState());
        assertTrue(engine.movePlayer(PlayerController.Direction.RIGHT));

        assertEquals(GameState.FINISHED, engine.getState());
        assertEquals(6, engine.getPlayerController().getTotalCost());
        assertNotNull(optimalRef.get());
        assertEquals("Dijkstra", optimalRef.get().getAlgorithmName());
        assertEquals(4, optimalRef.get().getTotalCost());
        assertTrue(engine.getPlayerController().getTotalCost() > optimalRef.get().getTotalCost());
    }

    @Test
    void handlesStartEqualsGoalAndValidatesInvalidInputs() {
        Grid same = new Grid(3, 3);
        same.setStart(new Position(1, 1));
        same.setGoal(new Position(1, 1));

        GameEngine engine = new GameEngine(same, new ComparisonService(0, 1));
        assertTrue(engine.startPlaying(true));
        assertEquals(GameState.FINISHED, engine.getState());
        assertEquals(0, engine.getPlayerController().getTotalCost());
        assertEquals(0, engine.getLastResult().getTotalCost());

        PlayerController controller = new PlayerController();
        assertThrows(NullPointerException.class, () -> controller.start(null, false));
        assertThrows(IllegalArgumentException.class, () -> controller.start(same, true, -1));

        Grid wallStart = new Grid(3, 3);
        wallStart.setType(wallStart.getStart(), CellType.WALL);
        assertThrows(IllegalStateException.class, () -> controller.start(wallStart, false));
        GameEngine wallEngine = new GameEngine(wallStart, new ComparisonService(0, 1));
        assertFalse(wallEngine.startPlaying(false));
    }
}
