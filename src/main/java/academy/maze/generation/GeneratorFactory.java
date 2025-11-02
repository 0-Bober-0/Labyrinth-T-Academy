package academy.maze.generation;

import academy.maze.dto.AlgorithmType;
import academy.maze.exception.MazeAlgorithmException;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.generation.algorithm.MazeGeneratorDFS;
import academy.maze.generation.algorithm.MazeGeneratorKruskal;
import academy.maze.generation.algorithm.MazeGeneratorPrim;
import academy.maze.generation.algorithm.MazeGeneratorRecursiveDivision;
import academy.util.RandomProvider;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

/**
 * Фабрика для создания генераторов лабиринтов. Предоставляет статический метод для создания экземпляров генераторов на
 * основе названия алгоритма.
 */
@Slf4j
@UtilityClass
public final class GeneratorFactory {

    /**
     * Создает генератор лабиринтов для указанного алгоритма.
     *
     * @param algorithm название алгоритма генерации
     * @return экземпляр генератора для указанного алгоритма
     * @throws MazeAlgorithmException если алгоритм не поддерживается
     * @throws MazeConfigurationException если algorithm равен null
     */
    public static Generator createGenerator(String algorithm) {
        log.debug("Создание генератора для алгоритма: {}", algorithm);

        if (algorithm == null) {
            throw new MazeConfigurationException("Algorithm cannot be null");
        }

        AlgorithmType type = AlgorithmType.fromString(algorithm);
        log.debug("Определен тип алгоритма: {}", type);

        return switch (type) {
            case DFS -> new MazeGeneratorDFS(RandomProvider.getInstance());
            case PRIM -> new MazeGeneratorPrim(RandomProvider.getInstance());
            case KRUSKAL -> new MazeGeneratorKruskal(RandomProvider.getInstance());
            case RECURSIVE -> new MazeGeneratorRecursiveDivision(RandomProvider.getInstance());
            default -> throw new MazeAlgorithmException("Unsupported generator algorithm: " + algorithm);
        };
    }
}
