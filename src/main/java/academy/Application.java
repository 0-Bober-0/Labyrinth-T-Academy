package academy;

import academy.cli.GenerateCommand;
import academy.cli.SolveCommand;
import academy.maze.exception.MazeAlgorithmException;
import academy.maze.exception.MazeConfigurationException;
import academy.maze.exception.MazeGenerationException;
import academy.maze.exception.MazeIOException;
import academy.maze.exception.MazeSolvingException;
import academy.maze.exception.MazeValidationException;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IExecutionExceptionHandler;
import picocli.CommandLine.ParseResult;

/**
 * Главный класс приложения
 *
 * @author Alexandr Daev
 */
@Slf4j
@Command(
        name = "maze-app",
        version = "1.0",
        mixinStandardHelpOptions = true,
        description = "Maze generator and solver CLI application.",
        subcommands = {GenerateCommand.class, SolveCommand.class})
public class Application implements Runnable {

    /**
     * Точка входа в приложение Методом setExecutionExceptionHandler обрабатываются исключения, чтоб не было видно всего
     * ковра по каким классам прошло исключение Удобно для пользователя. Видит одну строчку и почему произошла ошибка, а
     * не всю жесть
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application())
                .setExecutionExceptionHandler(new IExecutionExceptionHandler() {
                    @Override
                    public int handleExecutionException(
                            Exception ex, CommandLine commandLine, ParseResult parseResult) {
                        if (ex instanceof MazeValidationException
                                || ex instanceof MazeAlgorithmException
                                || ex instanceof MazeConfigurationException
                                || ex instanceof MazeGenerationException
                                || ex instanceof MazeIOException
                                || ex instanceof MazeSolvingException) {
                            commandLine
                                    .getErr()
                                    .println(commandLine.getColorScheme().errorText(ex.getMessage()));
                            return 1;
                        }
                        throw new CommandLine.ExecutionException(commandLine, ex.getMessage(), ex);
                    }
                })
                .execute(args);
        System.exit(exitCode);
    }

    /** Настройка приложения и запуск */
    @Override
    public void run() {
        CommandLine.usage(this, System.out);
        System.setProperty("line.separator", "\n");
    }
}
