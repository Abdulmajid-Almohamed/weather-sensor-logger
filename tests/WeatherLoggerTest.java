import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WeatherLoggerTest {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("weather-logger-test-");
        Path file = directory.resolve("readings.txt");
        try {
            WeatherLogger logger = new WeatherLogger(file.toString());
            for (int i = 0; i < 100; i++) {
                logger.log("reading[" + i + "]");
            }
            logger.shutdown();

            List<String> first = Files.readAllLines(file);
            if (first.size() != 100) {
                throw new AssertionError("Expected 100 flushed messages, got " + first.size());
            }
            for (int i = 0; i < 100; i++) {
                if (!first.get(i).endsWith("reading[" + i + "]")) {
                    throw new AssertionError("Unexpected message order at index " + i);
                }
            }

            WeatherLogger secondLogger = new WeatherLogger(file.toString());
            secondLogger.log("appended-reading");
            secondLogger.shutdown();
            List<String> appended = Files.readAllLines(file);
            if (appended.size() != 101
                    || !appended.subList(0, 100).equals(first)
                    || !appended.get(100).endsWith("appended-reading")) {
                throw new AssertionError("A later logger must append without losing earlier messages");
            }
            System.out.println("PASS: queued messages flushed in order on shutdown; later messages appended");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
}
