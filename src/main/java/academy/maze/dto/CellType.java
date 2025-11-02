package academy.maze.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Енам с типами поверхностей. */
@RequiredArgsConstructor
public enum CellType {
    /** Стена (непроходимая ячейка) */
    WALL("🟥", "#", Double.MAX_VALUE),

    /** Пустое пространство (проходимая ячейка) */
    PATH("⬜", " ", 1.0),

    /** Начальная точка */
    START("🟢", "O", 1.0),

    /** Конечная точка */
    END("🔴", "X", 1.0),

    /** Точка маршрута */
    ROUTE("🟡", ".", 1.0),

    /** Болото (высокая стоимость) */
    SWAMP("🟤", "~", 3.0),

    /** Песок (повышенная стоимость) */
    SAND("🟡", ".", 2.0),

    /** Каменистая местность */
    ROCK("⚫", "*", 1.5),

    /** Монетка (уменьшает стоимость) */
    COIN("🪙", "c", 0.5),

    /** Хорошая дорога */
    ROAD("🟢", "=", 0.3),

    /** Лёд (очень низкая стоимость) */
    ICE("🔵", "i", 0.2);

    private final String emoji;
    private final String symbol;

    @Getter
    private final double cost;

    private static boolean useUnicode = true;

    /** Устанавливает использование Unicode символов. */
    public static void setUseUnicode(boolean useUnicode) {
        CellType.useUnicode = useUnicode;
    }

    /** Возвращает строковое представление типа ячейки. Зависит от настройки useUnicode. */
    public String getSymbol() {
        return useUnicode ? emoji : symbol;
    }

    public boolean isPassable() {
        return this != WALL;
    }

    /** Преобразует строку в CellType с поддержкой Unicode и emoji. */
    public static CellType fromString(String symbol) {
        return switch (symbol) {
            case "🟥", "#" -> WALL;
            case "", "O", "💜" -> START;
            case "🔴", "X" -> END;
            case "🟡", "." -> ROUTE;

            case "🟤", "~" -> SWAMP;
            case "🟢", "=" -> ROAD;
            case "🔵", "i" -> ICE;
            case "⚫", "*" -> ROCK;
            case "🪙", "c" -> COIN;

            default -> PATH;
        };
    }
}
