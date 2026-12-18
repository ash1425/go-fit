# Fit - Workout Tracker (Clean Code Workshop)

A small command-line workout tracker, written in two languages, for a clean code hands-on session.
The code works and is tested, but it has rough edges on purpose: the exercise is to find them and refactor safely.

| Folder | Language | Run | Test |
|--------|----------|-----|------|
| [`jFit`](jFit) | Java 17+ (Maven) | `mvn -q compile exec:java` | `mvn test` |
| [`pFit`](pFit) | Python 3.9+ (no dependencies) | `python3 main.py` | `python3 -m unittest -v` |

Both versions have the same features and the same 13 tests:

- Record walking, cycling or running workouts with date, time, duration and distance
- List all workouts for a customer, with average speed
- Data persisted in a local JSON file
