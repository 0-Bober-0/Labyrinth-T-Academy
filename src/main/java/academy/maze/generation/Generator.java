package academy.maze.generation;

import academy.maze.dto.Maze;
import java.util.Optional;

/** Интерфейс генератора лабиринтов. Определяет контракт для всех реализаций генераторов лабиринтов. */
public interface Generator {

    /**
     * Генерирует лабиринт указанного размера.
     *
     * @param width ширина лабиринта (количество клеток)
     * @param height высота лабиринта (количество клеток)
     * @return Optional со сгенерированным лабиринтом
     */
    Optional<Maze> generate(int width, int height);
}
