package academy.maze.service.impl;

import academy.io.MazeIOFactory;
import academy.io.output.MazeWriter;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.exception.MazeGenerationException;
import academy.maze.generation.Generator;
import academy.maze.generation.GeneratorFactory;
import academy.maze.generation.TerrainApplier;
import academy.maze.service.MazeGenerationService;
import academy.util.RandomProvider;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/** Реализация сервиса генерации лабиринтов. */
@Slf4j
@Builder
public class DefaultMazeGenerationService implements MazeGenerationService {

    /**
     * Генерация лабиринта.
     *
     * @param algorithm алгоритм генерации
     * @param width ширина
     * @param height высота
     * @param useTerrain применять ли типы поверхностей
     * @return генерированный лабиринт
     * @throws MazeGenerationException при ошибке генерации лабиринта
     * @throws MazeConfigurationException при ошибке конфигурации лабиринта
     */
    @Override
    public Maze generateMaze(String algorithm, int width, int height, boolean useTerrain) {
        log.info("Генерация лабиринта. Алгоритм: {}, размер: {}x{}", algorithm, width, height);

        validateDimensions(width, height);

        Generator generator = GeneratorFactory.createGenerator(algorithm);
        log.debug("Создан генератор: {}", generator.getClass().getSimpleName());

        Maze maze = generator
                .generate(width, height)
                .orElseThrow(() -> new MazeGenerationException("Failed to generate maze"));

        log.info("Лабиринт сгенерирован успешно. Размер: {}x{}", maze.getWidth(), maze.getHeight());

        if (useTerrain) {
            applyTerrain(maze);
        }

        return maze;
    }

    /**
     * Вывод лабиринта.
     *
     * @param maze лабиринт
     * @param outputPath путь для сохранения
     * @param useUnicodeSymbols использовать ли юникодные символы
     * @throws MazeConfigurationException при ошибке конфигурации лабиринта
     */
    @Override
    public void outputMaze(@NotNull Maze maze, String outputPath, boolean useUnicodeSymbols) {
        CellType.setUseUnicode(useUnicodeSymbols);
        log.debug("Режим символов: {}", useUnicodeSymbols ? "Unicode" : "текстовый");

        MazeWriter writer = MazeIOFactory.createFileWriter();

        if (outputPath == null) {
            log.debug("Вывод в консоль");
            String mazeStr = writer.mazeToString(maze);
            System.out.println(mazeStr);
        } else {
            log.info("Запись лабиринта в файл: {}", outputPath);
            writer.writeMaze(maze, outputPath);
            log.info("Лабиринт сохранен в: {}", outputPath);
        }
    }

    /**
     * Валидация размеров лабиринта.
     *
     * @param width ширина
     * @param height высота
     * @throws MazeConfigurationException при ошибке конфигурации лабиринта
     */
    private void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new MazeConfigurationException(
                    String.format("Invalid maze dimensions: %dx%d. Width and height must be positive.", width, height));
        }
        if (width > 1000 || height > 1000) {
            throw new MazeConfigurationException(String.format(
                    "Maze dimensions too large: %dx%d. Maximum allowed size is 1000x1000.", width, height));
        }
    }

    /**
     * Применение типов поверхностей.
     *
     * @param maze
     */
    private void applyTerrain(Maze maze) {
        TerrainApplier terrainApplier =
                TerrainApplier.builder().random(RandomProvider.getInstance()).build();
        terrainApplier.applyTerrain(maze);
        log.info("Применены типы поверхностей к лабиринту");
    }
}
