package academy.maze.dto;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CellTypeTest {

    @Test
    @DisplayName("Переключение между Unicode и текстовыми символами")
    void testUnicodeSwitching() {
        boolean originalState = true;

        try {
            CellType.setUseUnicode(true);
            assertEquals("🟥", CellType.WALL.getSymbol());

            CellType.setUseUnicode(false);
            assertEquals("#", CellType.WALL.getSymbol());
        } finally {
            // Восстанавливаем исходное состояние
            CellType.setUseUnicode(originalState);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "🟥, WALL",
        "🟢, ROAD",
        "🔴, END",
        "🟡, ROUTE",
        "⬜, PATH",
        "#, WALL",
        "O, START",
        "X, END",
        "., ROUTE",
        "' ', PATH",
        "'', START"
    })
    @DisplayName("Парсинг символов в CellType")
    void testFromString(String symbol, CellType expectedType) {
        // Обработка null и пустых строк
        if (symbol == null) {
            symbol = "";
        }

        // Устанавливаем соответствующий режим
        CellType.setUseUnicode(symbol.length() > 1);

        assertEquals(expectedType, CellType.fromString(symbol));
    }

    @Test
    @DisplayName("Проверка стоимости клеток")
    void testCellCosts() {
        assertEquals(Double.MAX_VALUE, CellType.WALL.getCost());
        assertEquals(1.0, CellType.PATH.getCost());
        assertEquals(1.0, CellType.START.getCost());
        assertEquals(1.0, CellType.END.getCost());
        assertEquals(1.0, CellType.ROUTE.getCost());
    }
}
