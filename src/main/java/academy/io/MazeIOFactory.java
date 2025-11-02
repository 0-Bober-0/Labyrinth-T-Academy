package academy.io;

import academy.io.input.MazeReader;
import academy.io.input.ReaderFile;
import academy.io.output.MazeWriter;
import academy.io.output.WriterFile;

/** Фабрика для создания экземпляров читателей и писателей лабиринтов. */
public class MazeIOFactory {

    /** Создает стандартный читатель лабиринтов из файлов. */
    public static MazeReader createFileReader() {
        return new ReaderFile();
    }

    /** Создает стандартный писатель лабиринтов в файлы. */
    public static MazeWriter createFileWriter() {
        return new WriterFile();
    }
}
