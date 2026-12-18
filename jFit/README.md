# JFit - Workout Tracker

A command-line application for tracking walking, cycling, and running workouts.

Requires Java 17+ and Maven.

## Running the Application

```bash
mvn -q compile exec:java
```

## Running Tests

```bash
mvn test
```

Or use the test script:
```bash
chmod +x run_tests.sh
./run_tests.sh
```

## Features

- Record workouts with date, time, duration, and distance
- List all workouts for a specific customer
- Data persisted in JSON file
