package academy.maze.dto;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PointTest {

    @Test
    @DisplayName("Создание точки с валидными координатами")
    void createPointWithValidCoordinates() {
        Point point = new Point(5, 10);

        assertEquals(5, point.x());
        assertEquals(10, point.y());
    }

    @Test
    @DisplayName("Равенство точек")
    void testPointEquality() {
        Point point1 = new Point(3, 4);
        Point point2 = new Point(3, 4);
        Point point3 = new Point(3, 5);

        assertEquals(point1, point2);
        assertNotEquals(point1, point3);
        assertEquals(point1.hashCode(), point2.hashCode());
    }

    @ParameterizedTest
    @CsvSource({"1, 1, 1, 1, true", "1, 1, 2, 1, false", "1, 1, 1, 2, false"})
    @DisplayName("Параметризованное тестирование равенства точек")
    void parameterizedPointEquality(int x1, int y1, int x2, int y2, boolean expected) {
        Point point1 = new Point(x1, y1);
        Point point2 = new Point(x2, y2);

        assertEquals(expected, point1.equals(point2));
    }

    @Test
    @DisplayName("Строковое представление точки")
    void testToString() {
        Point point = new Point(7, 8);
        String result = point.toString();

        assertTrue(result.contains("7"));
        assertTrue(result.contains("8"));
    }
}
