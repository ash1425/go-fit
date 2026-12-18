import sys
from datetime import datetime

from repository import WorkoutRepository
from workout import Workout


def main():
    reader = sys.stdin
    repo = WorkoutRepository()

    while True:
        print("\n=== Workout Tracker ===")
        print("1. Record Workout")
        print("2. List Workouts")
        print("3. Exit")
        print("Choose option: ", end="", flush=True)

        choice = reader.readline()
        choice = choice.strip()

        if choice == "1":
            record_workout(reader, repo)
        elif choice == "2":
            list_workouts(reader, repo)
        elif choice == "3":
            print("Goodbye!")
            break
        else:
            print("Invalid option")


def record_workout(reader, repo):
    workout = Workout()

    print("Enter Customer ID: ", end="")
    customerId = reader.readline()
    workout.customer_id = customerId.strip()

    print("Enter workout type (walking/cycling/running): ", end="")
    workoutType = reader.readline()
    workout.type = workoutType.strip()

    if workout.type != "walking" and workout.type != "cycling" and workout.type != "running":
        print("Invalid workout type! Must be walking, cycling or running")
        return

    print("Enter date (YYYY-MM-DD): ", end="")
    date = reader.readline()
    workout.date = date.strip()

    try:
        datetime.strptime(workout.date, "%Y-%m-%d")
    except:
        print("Invalid date format! Use YYYY-MM-DD")
        return

    print("Enter time (HH:MM): ", end="")
    timeStr = reader.readline()
    workout.time = timeStr.strip()

    try:
        datetime.strptime(workout.time, "%H:%M")
    except:
        print("Invalid time format! Use HH:MM")
        return

    print("Enter duration (minutes): ", end="")
    durationStr = reader.readline()
    try:
        duration = int(durationStr.strip())
    except:
        print("Invalid duration!")
        return
    workout.duration = duration

    print("Enter distance (metres): ", end="")
    distanceStr = reader.readline()
    try:
        distance = int(distanceStr.strip())
    except:
        print("Invalid distance!")
        return
    workout.distance = distance

    repo.save(workout)
    print("Workout recorded successfully!")


def list_workouts(reader, repo):
    print("Enter Customer ID: ", end="")
    customerId = reader.readline()
    customerId = customerId.strip()

    workouts = repo.fetch(customerId)

    if len(workouts) == 0:
        print("No workouts found for this customer!")
        return

    print("\n=== Your Workouts ===")
    for w in workouts:
        if w.type == "walking":
            print("\nType: Walking")
        elif w.type == "cycling":
            print("\nType: Cycling")
        elif w.type == "running":
            print("\nType: Running")
        print("Date: %s" % w.date)
        print("Time: %s" % w.time)
        print("Duration: %d minutes" % w.duration)
        print("Distance: %d metres" % w.distance)

        if w.duration > 0:
            speed = float(w.distance) / float(w.duration)
            print("Average Speed: %.2f metres/minute" % speed)


if __name__ == "__main__":
    main()
