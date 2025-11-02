package academy.maze.generation;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.util.List;
import java.util.Random;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

/**
 * Класс для применения различных типов поверхностей к лабиринту Определенный процент клеток будет иметь определенный
 * тип поверхности За счёт типа поверхности увеличивается сложность прохождения определённой клетки
 */
@Slf4j
@Builder
public class TerrainApplier {

    private final Random random;

    /**
     * Применяет различные типы поверхностей к лабиринту
     *
     * @param maze лабиринт для модификации
     */
    public void applyTerrain(@NotNull Maze maze) {
        List<List<CellType>> grid = maze.cells();

        for (List<CellType> row : grid) {
            for (int i = 0; i < row.size(); i++) {
                CellType current = row.get(i);
                if (current == CellType.PATH) {
                    applyTerrainToCell(row, i);
                }
            }
        }
        log.debug("Применены типы поверхностей к лабиринту");
    }

    /**
     * Применяет случайный тип поверхности к конкретной клетке
     *
     * @param row строка клеток
     * @param index индекс клетки
     */
    private void applyTerrainToCell(@NotNull List<CellType> row, int index) {
        double chance = random.nextDouble();

        if (chance < 0.05) {
            row.set(index, CellType.SWAMP);
        } else if (chance < 0.10) {
            row.set(index, CellType.SAND);
        } else if (chance < 0.14) {
            row.set(index, CellType.ROCK);
        } else if (chance < 0.17) {
            row.set(index, CellType.COIN);
        } else if (chance < 0.19) {
            row.set(index, CellType.ROAD);
        } else if (chance < 0.20) {
            row.set(index, CellType.ICE);
        }
    }
}
