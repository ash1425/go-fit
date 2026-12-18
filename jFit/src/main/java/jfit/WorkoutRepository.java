package jfit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class WorkoutRepository {

    static String filename = "workouts.json";

    public boolean save(Workout workout) {
        List<Workout> workouts = null;
        try {
            String file = new String(Files.readAllBytes(Paths.get(filename)));
            workouts = new Gson().fromJson(file, new TypeToken<List<Workout>>() {}.getType());
        } catch (Exception e) {
        }
        if (workouts == null) {
            workouts = new ArrayList<>();
        }

        workouts.add(workout);

        try {
            String data = new GsonBuilder().setPrettyPrinting().create().toJson(workouts);
            Files.write(Paths.get(filename), data.getBytes());
        } catch (Exception e) {
        }

        return true;
    }

    public List<Workout> fetch(String customerId) {
        String file;
        try {
            file = new String(Files.readAllBytes(Paths.get(filename)));
        } catch (Exception e) {
            return new ArrayList<>();
        }

        List<Workout> workouts = new Gson().fromJson(file, new TypeToken<List<Workout>>() {}.getType());

        List<Workout> customerWorkouts = new ArrayList<>();
        for (Workout w : workouts) {
            if (w.customerId.equals(customerId)) {
                customerWorkouts.add(w);
            }
        }

        return customerWorkouts;
    }
}
