package jfit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WorkoutRepositoryTest {

    @Test
    public void testSave() throws Exception {
        String testFile = "test_workouts.json";

        // Temporarily replace the filename
        String originalFile = "workouts.json";
        replaceFilename(testFile);

        try {
            WorkoutRepository repo = new WorkoutRepository();

            Workout workout = new Workout();
            workout.customerId = "C001";
            workout.type = "running";
            workout.date = "2024-01-15";
            workout.time = "08:30";
            workout.duration = 30;
            workout.distance = 5000;

            boolean ok = repo.save(workout);
            if (!ok) {
                fail("Save failed");
            }

            String data = new String(Files.readAllBytes(Paths.get(testFile)));

            List<Workout> workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());

            assertEquals(1, workouts.size(), "Expected 1 workout");
            assertEquals("C001", workouts.get(0).customerId, "Expected CustomerID C001");
        } finally {
            replaceFilename(originalFile);
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testSaveMultiple() throws Exception {
        String testFile = "test_workouts_multiple.json";

        String originalFile = "workouts.json";
        replaceFilename(testFile);

        try {
            WorkoutRepository repo = new WorkoutRepository();

            Workout workout1 = workout("C001", "walking", "2024-01-15", "08:00", 20, 2000);
            Workout workout2 = workout("C002", "cycling", "2024-01-16", "09:00", 45, 15000);

            repo.save(workout1);
            repo.save(workout2);

            String data = new String(Files.readAllBytes(Paths.get(testFile)));
            List<Workout> workouts = new Gson().fromJson(data, new TypeToken<List<Workout>>() {}.getType());

            assertEquals(2, workouts.size(), "Expected 2 workouts");
        } finally {
            replaceFilename(originalFile);
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testFetch() throws Exception {
        String testFile = "test_workouts_fetch.json";

        String originalFile = "workouts.json";
        replaceFilename(testFile);

        try {
            List<Workout> workouts = Arrays.asList(
                    workout("C001", "running", "2024-01-15", "08:00", 30, 5000),
                    workout("C002", "walking", "2024-01-16", "09:00", 20, 2000),
                    workout("C001", "cycling", "2024-01-17", "10:00", 45, 15000)
            );

            String data = new GsonBuilder().setPrettyPrinting().create().toJson(workouts);
            Files.write(Paths.get(testFile), data.getBytes());

            WorkoutRepository repo = new WorkoutRepository();
            List<Workout> result = repo.fetch("C001");

            assertEquals(2, result.size(), "Expected 2 workouts for C001");

            for (Workout w : result) {
                assertEquals("C001", w.customerId, "Expected CustomerID C001");
            }
        } finally {
            replaceFilename(originalFile);
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testFetchNoResults() throws Exception {
        String testFile = "test_workouts_empty.json";

        String originalFile = "workouts.json";
        replaceFilename(testFile);

        try {
            List<Workout> workouts = Arrays.asList(
                    workout("C001", "running", "2024-01-15", "08:00", 30, 5000)
            );

            String data = new GsonBuilder().setPrettyPrinting().create().toJson(workouts);
            Files.write(Paths.get(testFile), data.getBytes());

            WorkoutRepository repo = new WorkoutRepository();
            List<Workout> result = repo.fetch("C999");

            assertEquals(0, result.size(), "Expected 0 workouts for C999");
        } finally {
            replaceFilename(originalFile);
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    public void testFetchFileNotExists() {
        String testFile = "nonexistent.json";

        String originalFile = "workouts.json";
        replaceFilename(testFile);

        try {
            WorkoutRepository repo = new WorkoutRepository();
            List<Workout> result = repo.fetch("C001");

            assertEquals(0, result.size(), "Expected 0 workouts when file doesn't exist");
        } finally {
            replaceFilename(originalFile);
        }
    }

    static Workout workout(String customerId, String type, String date, String time, int duration, int distance) {
        Workout w = new Workout();
        w.customerId = customerId;
        w.type = type;
        w.date = date;
        w.time = time;
        w.duration = duration;
        w.distance = distance;
        return w;
    }

    // Helper function to replace filename in repository (for testing purposes)
    static void replaceFilename(String newFile) {
        WorkoutRepository.filename = newFile;
    }
}
