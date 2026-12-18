package jfit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static jfit.WorkoutRepositoryTest.replaceFilename;
import static jfit.WorkoutRepositoryTest.workout;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest {

    @Test
    public void testRecordWorkoutSuccess() throws Exception {
        String testFile = "test_record.json";

        replaceFilename(testFile);

        try {
            String input = "C001\nrunning\n2024-01-15\n08:30\n30\n5000\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            Main.recordWorkout(reader, repo);

            String data = new String(Files.readAllBytes(Paths.get(testFile)));
            List<Workout> workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());

            assertEquals(1, workouts.size(), "Expected 1 workout");

            Workout w = workouts.get(0);
            assertEquals("C001", w.customerId, "Expected CustomerID C001");
            assertEquals("running", w.type, "Expected Type running");
            assertEquals("2024-01-15", w.date, "Expected Date 2024-01-15");
            assertEquals("08:30", w.time, "Expected Time 08:30");
            assertEquals(30, w.duration, "Expected Duration 30");
            assertEquals(5000, w.distance, "Expected Distance 5000");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testRecordWorkoutInvalidWorkoutType() throws Exception {
        String testFile = "test_invalid_type.json";

        replaceFilename(testFile);

        try {
            String input = "C001\nswimming\n2024-01-15\n08:30\n30\n5000\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            Main.recordWorkout(reader, repo);

            List<Workout> workouts = new ArrayList<>();
            if (Files.exists(Paths.get(testFile))) {
                String data = new String(Files.readAllBytes(Paths.get(testFile)));
                workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());
            }

            assertEquals(0, workouts.size(), "Expected 0 workouts for invalid type");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testRecordWorkoutInvalidDate() throws Exception {
        String testFile = "test_invalid_date.json";

        replaceFilename(testFile);

        try {
            String input = "C001\nrunning\n2024-13-45\n08:30\n30\n5000\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            Main.recordWorkout(reader, repo);

            List<Workout> workouts = new ArrayList<>();
            if (Files.exists(Paths.get(testFile))) {
                String data = new String(Files.readAllBytes(Paths.get(testFile)));
                workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());
            }

            assertEquals(0, workouts.size(), "Expected 0 workouts for invalid date");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testRecordWorkoutInvalidTime() throws Exception {
        String testFile = "test_invalid_time.json";

        replaceFilename(testFile);

        try {
            String input = "C001\nrunning\n2024-01-15\n25:99\n30\n5000\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            Main.recordWorkout(reader, repo);

            List<Workout> workouts = new ArrayList<>();
            if (Files.exists(Paths.get(testFile))) {
                String data = new String(Files.readAllBytes(Paths.get(testFile)));
                workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());
            }

            assertEquals(0, workouts.size(), "Expected 0 workouts for invalid time");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testRecordWorkoutMultipleWorkouts() throws Exception {
        String testFile = "test_multiple.json";

        replaceFilename(testFile);

        try {
            WorkoutRepository repo = new WorkoutRepository();

            String input1 = "C001\nwalking\n2024-01-15\n08:00\n20\n2000\n";
            BufferedReader reader1 = new BufferedReader(new StringReader(input1));
            Main.recordWorkout(reader1, repo);

            String input2 = "C002\ncycling\n2024-01-16\n09:00\n45\n15000\n";
            BufferedReader reader2 = new BufferedReader(new StringReader(input2));
            Main.recordWorkout(reader2, repo);

            String data = new String(Files.readAllBytes(Paths.get(testFile)));
            List<Workout> workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());

            assertEquals(2, workouts.size(), "Expected 2 workouts");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testListWorkoutsSuccess() throws Exception {
        String testFile = "test_list.json";

        replaceFilename(testFile);

        try {
            List<Workout> workouts = Arrays.asList(
                    workout("C001", "running", "2024-01-15", "08:00", 30, 5000),
                    workout("C002", "walking", "2024-01-16", "09:00", 20, 2000),
                    workout("C001", "cycling", "2024-01-17", "10:00", 45, 15000)
            );

            String data = new GsonBuilder().setPrettyPrinting().create().toJson(workouts);
            Files.write(Paths.get(testFile), data.getBytes());

            String input = "C001\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream oldStdout = System.out;
            System.setOut(new PrintStream(buf));

            Main.listWorkouts(reader, repo);

            System.setOut(oldStdout);
            String output = buf.toString();

            assertTrue(output.contains("Running"), "Expected output to contain 'Running'");
            assertTrue(output.contains("Cycling"), "Expected output to contain 'Cycling'");
            assertTrue(output.contains("2024-01-15"), "Expected output to contain date 2024-01-15");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testListWorkoutsNoWorkoutsFound() throws Exception {
        String testFile = "test_list_empty.json";

        replaceFilename(testFile);

        try {
            List<Workout> workouts = Arrays.asList(
                    workout("C001", "running", "2024-01-15", "08:00", 30, 5000)
            );

            String data = new GsonBuilder().setPrettyPrinting().create().toJson(workouts);
            Files.write(Paths.get(testFile), data.getBytes());

            String input = "C999\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream oldStdout = System.out;
            System.setOut(new PrintStream(buf));

            Main.listWorkouts(reader, repo);

            System.setOut(oldStdout);
            String output = buf.toString();

            assertTrue(output.contains("No workouts found"), "Expected 'No workouts found' message");
        } finally {
            replaceFilename("workouts.json");
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testListWorkoutsFileNotExists() throws Exception {
        String testFile = "nonexistent_list.json";

        replaceFilename(testFile);

        try {
            String input = "C001\n";
            BufferedReader reader = new BufferedReader(new StringReader(input));
            WorkoutRepository repo = new WorkoutRepository();

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            PrintStream oldStdout = System.out;
            System.setOut(new PrintStream(buf));

            Main.listWorkouts(reader, repo);

            System.setOut(oldStdout);
            String output = buf.toString();

            assertTrue(output.contains("No workouts found"), "Expected 'No workouts found' message when file doesn't exist");
        } finally {
            replaceFilename("workouts.json");
        }
    }
}
