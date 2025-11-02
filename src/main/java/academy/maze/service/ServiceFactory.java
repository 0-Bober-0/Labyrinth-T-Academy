package academy.maze.service;

import academy.maze.service.impl.DefaultMazeGenerationService;
import academy.maze.service.impl.DefaultMazeSolvingService;

/** Фабрика сервисов */
public class ServiceFactory {

    /**
     * Создание сервиса генерации лабиринта
     *
     * @return MazeGenerationService
     */
    public static MazeGenerationService createMazeGenerationService() {
        return DefaultMazeGenerationService.builder().build();
    }

    /**
     * Создание сервиса решения лабиринта
     *
     * @return MazeSolvingService
     */
    public static MazeSolvingService createMazeSolvingService() {
        return DefaultMazeSolvingService.builder().build();
    }
}
