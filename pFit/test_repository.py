import json
import os
import unittest

import repository
from repository import WorkoutRepository
from workout import Workout


class TestWorkoutRepository(unittest.TestCase):

    def test_save(self):
        test_file = "test_workouts.json"

        # Temporarily replace the filename
        original_file = "workouts.json"
        replace_filename(test_file)

        try:
            repo = WorkoutRepository()

            workout = Workout(
                customer_id="C001",
                type="running",
                date="2024-01-15",
                time="08:30",
                duration=30,
                distance=5000,
            )

            err = repo.save(workout)
            if err is not None:
                self.fail("Save failed: %s" % err)

            with open(test_file) as f:
                workouts = json.load(f)

            self.assertEqual(1, len(workouts), "Expected 1 workout")
            self.assertEqual("C001", workouts[0]["customerId"], "Expected CustomerID C001")
        finally:
            replace_filename(original_file)
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_save_multiple(self):
        test_file = "test_workouts_multiple.json"

        original_file = "workouts.json"
        replace_filename(test_file)

        try:
            repo = WorkoutRepository()

            workout1 = Workout("C001", "walking", "2024-01-15", "08:00", 20, 2000)
            workout2 = Workout("C002", "cycling", "2024-01-16", "09:00", 45, 15000)

            repo.save(workout1)
            repo.save(workout2)

            with open(test_file) as f:
                workouts = json.load(f)

            self.assertEqual(2, len(workouts), "Expected 2 workouts")
        finally:
            replace_filename(original_file)
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_fetch(self):
        test_file = "test_workouts_fetch.json"

        original_file = "workouts.json"
        replace_filename(test_file)

        try:
            workouts = [
                {"customerId": "C001", "type": "running", "date": "2024-01-15", "time": "08:00", "duration": 30, "distance": 5000},
                {"customerId": "C002", "type": "walking", "date": "2024-01-16", "time": "09:00", "duration": 20, "distance": 2000},
                {"customerId": "C001", "type": "cycling", "date": "2024-01-17", "time": "10:00", "duration": 45, "distance": 15000},
            ]

            with open(test_file, "w") as f:
                json.dump(workouts, f, indent=2)

            repo = WorkoutRepository()
            result = repo.fetch("C001")

            self.assertEqual(2, len(result), "Expected 2 workouts for C001")

            for w in result:
                self.assertEqual("C001", w.customer_id, "Expected CustomerID C001")
        finally:
            replace_filename(original_file)
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_fetch_no_results(self):
        test_file = "test_workouts_empty.json"

        original_file = "workouts.json"
        replace_filename(test_file)

        try:
            workouts = [
                {"customerId": "C001", "type": "running", "date": "2024-01-15", "time": "08:00", "duration": 30, "distance": 5000},
            ]

            with open(test_file, "w") as f:
                json.dump(workouts, f, indent=2)

            repo = WorkoutRepository()
            result = repo.fetch("C999")

            self.assertEqual(0, len(result), "Expected 0 workouts for C999")
        finally:
            replace_filename(original_file)
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_fetch_file_not_exists(self):
        test_file = "nonexistent.json"

        original_file = "workouts.json"
        replace_filename(test_file)

        try:
            repo = WorkoutRepository()
            result = repo.fetch("C001")

            self.assertEqual(0, len(result), "Expected 0 workouts when file doesn't exist")
        finally:
            replace_filename(original_file)


# Helper function to replace filename in repository (for testing purposes)
def replace_filename(new_file):
    repository.filename = new_file


if __name__ == "__main__":
    unittest.main()
