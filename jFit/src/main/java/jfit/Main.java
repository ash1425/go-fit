package jfit;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

class Workout {
    String customerId;
    String type;
    String date;
    String time;
    int duration;
    int distance;
}

public class Main {

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        WorkoutRepository repo = new WorkoutRepository();

        while (true) {
            System.out.println("\n=== Workout Tracker ===");
            System.out.println("1. Record Workout");
            System.out.println("2. List Workouts");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            String choice = reader.readLine().trim();

            if (choice.equals("1")) {
                recordWorkout(reader, repo);
            } else if (choice.equals("2")) {
                listWorkouts(reader, repo);
            } else if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid option");
            }
        }
    }

    static void recordWorkout(BufferedReader reader, WorkoutRepository repo) throws IOException {
        Workout workout = new Workout();

        System.out.print("Enter Customer ID: ");
        String customerId = reader.readLine();
        workout.customerId = customerId.trim();

        System.out.print("Enter workout type (walking/cycling/running): ");
        String workoutType = reader.readLine();
        workout.type = workoutType.trim();

        if (!workout.type.equals("walking") && !workout.type.equals("cycling") && !workout.type.equals("running")) {
            System.out.println("Invalid workout type! Must be walking, cycling or running");
            return;
        }

        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = reader.readLine();
        workout.date = date.trim();

        try {
            LocalDate.parse(workout.date, DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT));
        } catch (Exception e) {
            System.out.println("Invalid date format! Use YYYY-MM-DD");
            return;
        }

        System.out.print("Enter time (HH:MM): ");
        String timeStr = reader.readLine();
        workout.time = timeStr.trim();

        try {
            LocalTime.parse(workout.time, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            System.out.println("Invalid time format! Use HH:MM");
            return;
        }

        System.out.print("Enter duration (minutes): ");
        String durationStr = reader.readLine();
        int duration;
        try {
            duration = Integer.parseInt(durationStr.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid duration!");
            return;
        }
        workout.duration = duration;

        System.out.print("Enter distance (metres): ");
        String distanceStr = reader.readLine();
        int distance;
        try {
            distance = Integer.parseInt(distanceStr.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid distance!");
            return;
        }
        workout.distance = distance;

        repo.save(workout);
        System.out.println("Workout recorded successfully!");
    }

    static void listWorkouts(BufferedReader reader, WorkoutRepository repo) throws IOException {
        System.out.print("Enter Customer ID: ");
        String customerId = reader.readLine();
        customerId = customerId.trim();

        java.util.List<Workout> workouts = repo.fetch(customerId);

        if (workouts.size() == 0) {
            System.out.println("No workouts found for this customer!");
            return;
        }

        System.out.println("\n=== Your Workouts ===");
        for (Workout w : workouts) {
            if (w.type.equals("walking")) {
                System.out.printf("\nType: Walking\n");
            } else if (w.type.equals("cycling")) {
                System.out.printf("\nType: Cycling\n");
            } else if (w.type.equals("running")) {
                System.out.printf("\nType: Running\n");
            }
            System.out.printf("Date: %s\n", w.date);
            System.out.printf("Time: %s\n", w.time);
            System.out.printf("Duration: %d minutes\n", w.duration);
            System.out.printf("Distance: %d metres\n", w.distance);

            if (w.duration > 0) {
                double speed = (double) w.distance / (double) w.duration;
                System.out.printf("Average Speed: %.2f metres/minute\n", speed);
            }
        }
    }
}
