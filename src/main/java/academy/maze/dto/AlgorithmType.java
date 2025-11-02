package academy.maze.dto;

import academy.maze.exception.MazeAlgorithmException;
import lombok.AllArgsConstructor;

/** Типы алгоритмов для генерации и решения лабиринтов. */
@AllArgsConstructor
public enum AlgorithmType {
    DFS("dfs"),
    PRIM("prim"),
    KRUSKAL("kruskal"),
    RECURSIVE("recursive"),

    ASTAR("astar"),
    DIJKSTRA("dijkstra"),
    BFS("bfs"),
    BELLMAN_FORD("bellman_ford");

    private final String value;

    /**
     * Преобразует строковое значение в тип алгоритма.
     *
     * @param value строковое представление алгоритма
     * @return соответствующий тип алгоритма
     * @throws MazeAlgorithmException если алгоритм не поддерживается
     */
    public static AlgorithmType fromString(String value) {
        for (AlgorithmType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new MazeAlgorithmException("Unknown algorithm type: " + value);
    }
}
