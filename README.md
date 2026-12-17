# Weather Sensor Logger

A Java application that displays simulated temperature readings on a map and saves them to a log file. It was built as a university group project using a course-provided weather simulator.

## How it works

The application asks the simulator for its sensor list, then reads each sensor every 500 ms while updates are active. Requests and replies use a small binary protocol through Java data streams.

Readings are displayed on the map and passed to a separate logging thread. A shared buffer holds messages until the logger writes them, so the file writing is kept out of the polling loop. Closing the window cancels polling and asks the logger to finish its queued messages before stopping.

The readings are simulated; the application does not connect to physical weather sensors.

## Built with

Java, Swing-based course tools, timers, threads, data streams and buffered file logging.

## Setup

Use JDK 21 or later. The original course library is included at `libs/assignment2.jar`.

From the project root on macOS or Linux:

```bash
mkdir -p out
javac --release 21 -cp 'libs/*' -d out src/*.java
java -cp 'out:libs/*' Main
```

On Windows, use `java -cp "out;libs/*" Main` to launch it.

Use the play/pause button to start or stop sensor polling. Readings are appended to `weather_log.txt` in the working directory.

## Project structure

```text
src/Main.java             Starts the simulator, logger and GUI
src/WeatherGUI.java       Sensor discovery, polling and map updates
src/WeatherLogger.java    Queued file writing and shutdown
src/WeatherProtocol.java  Protocol version and message types
libs/assignment2.jar      Original course library
SekvensDiagram/           Sequence diagram
tests/                    Logger integration test
```

## Tests

After building, compile and run the logger test:

```bash
javac --release 21 -cp 'out:libs/*' -d out tests/WeatherLoggerTest.java
java -Djava.awt.headless=true -cp 'out:libs/*' WeatherLoggerTest
```

On Windows, replace the classpath `:` with `;`.

The test writes 100 queued messages, checks their order after shutdown and verifies that a later logger instance appends to the same file. It uses a temporary file and does not open the GUI.

The complete source compiles with JDK 23 targeting Java 21, and the logger test passes. The map interface and live polling have not been retested during this check.

## Remaining work

GUI updates and play/pause state cross thread boundaries and need more concurrency testing. Polling uses blocking stream reads without an explicit timeout, so a stalled simulator can delay updates and shutdown.

The logger test covers queued messages followed by shutdown; it does not cover messages being added at the same time as shutdown or file-write failures.

Source and library details are in [CREDITS.md](CREDITS.md).
