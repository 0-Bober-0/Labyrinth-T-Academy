package academy.maze.solving.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import academy.maze.exception.MazeAlgorithmException;
import academy.maze.solving.Solver;
import academy.maze.solving.SolverFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SolverFactoryTest {

    @ParameterizedTest
    @CsvSource({"astar, AStarSolver", "dijkstra, DijkstraSolver", "bfs, BFSSolver", "bellman_ford, BellmanFordSolver"})
    @DisplayName("Создание решателей для поддерживаемых алгоритмов")
    void createSupportedSolvers(String algorithm, String expectedClassName) {
        Solver solver = SolverFactory.createSolver(algorithm);

        assertNotNull(solver);
        assertEquals(expectedClassName, solver.getClass().getSimpleName());
    }

    @Test
    @DisplayName("Создание решателя для неизвестного алгоритма вызывает исключение")
    void createUnknownSolverThrowsException() {
        assertThrows(MazeAlgorithmException.class, () -> {
            SolverFactory.createSolver("unknown");
        });
    }
}
