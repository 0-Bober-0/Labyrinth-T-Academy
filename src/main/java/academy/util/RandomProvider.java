package academy.util;

import java.util.Random;
import lombok.experimental.UtilityClass;

/** Провайдер случайных чисел для единообразной генерации. */
@UtilityClass
public class RandomProvider {

    /** Рандомный генератор. */
    private static final Random INSTANCE = new Random();

    /**
     * Возвращает новый экземпляр с новым seed.
     *
     * @return новый экземпляр с новым seed
     */
    public static Random getInstance() {
        return new Random(INSTANCE.nextLong());
    }
}
