package academy.maze.solving;

import academy.maze.dto.AlgorithmType;
import academy.maze.exception.MazeAlgorithmException;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.solving.algorithm.AStarSolver;
import academy.maze.solving.algorithm.BFSSolver;
import academy.maze.solving.algorithm.BellmanFordSolver;
import academy.maze.solving.algorithm.DijkstraSolver;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

/** Фабрика для создания решателей лабиринтов. */
@Slf4j
@UtilityClass
public final class SolverFactory {

    /**
     * Создает решатель лабиринтов для указанного алгоритма.
     *
     * @param algorithm название алгоритма решения
     * @return экземпляр решателя для указанного алгоритма
     * @throws MazeAlgorithmException если алгоритм не поддерживается
     * @throws MazeConfigurationException если algorithm равен null
     */
    public static Solver createSolver(String algorithm) {
        log.debug("Создание решателя для алгоритма: {}", algorithm);

        if (algorithm == null) {
            throw new MazeConfigurationException("Algorithm parameter cannot be null");
        }

        AlgorithmType type = AlgorithmType.fromString(algorithm);
        log.debug("Определен тип алгоритма: {}", type);

        return switch (type) {
            case ASTAR -> new AStarSolver();
            case DIJKSTRA -> new DijkstraSolver();
            case BFS -> new BFSSolver();
            case BELLMAN_FORD -> new BellmanFordSolver();
            default -> throw new MazeAlgorithmException("Unsupported solver algorithm: " + algorithm);
        };
    }
}
