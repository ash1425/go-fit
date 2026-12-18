import io
import json
import os
import sys
import unittest

from main import list_workouts, record_workout
from repository import WorkoutRepository
from test_repository import replace_filename


class TestMain(unittest.TestCase):

    def test_record_workout_success(self):
        test_file = "test_record.json"

        replace_filename(test_file)

        try:
            input = "C001\nrunning\n2024-01-15\n08:30\n30\n5000\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            record_workout(reader, repo)

            with open(test_file) as f:
                workouts = json.load(f)

            self.assertEqual(1, len(workouts), "Expected 1 workout")

            w = workouts[0]
            self.assertEqual("C001", w["customerId"], "Expected CustomerID C001")
            self.assertEqual("running", w["type"], "Expected Type running")
            self.assertEqual("2024-01-15", w["date"], "Expected Date 2024-01-15")
            self.assertEqual("08:30", w["time"], "Expected Time 08:30")
            self.assertEqual(30, w["duration"], "Expected Duration 30")
            self.assertEqual(5000, w["distance"], "Expected Distance 5000")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_record_workout_invalid_workout_type(self):
        test_file = "test_invalid_type.json"

        replace_filename(test_file)

        try:
            input = "C001\nswimming\n2024-01-15\n08:30\n30\n5000\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            record_workout(reader, repo)

            workouts = []
            if os.path.exists(test_file):
                with open(test_file) as f:
                    workouts = json.load(f)

            self.assertEqual(0, len(workouts), "Expected 0 workouts for invalid type")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_record_workout_invalid_date(self):
        test_file = "test_invalid_date.json"

        replace_filename(test_file)

        try:
            input = "C001\nrunning\n2024-13-45\n08:30\n30\n5000\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            record_workout(reader, repo)

            workouts = []
            if os.path.exists(test_file):
                with open(test_file) as f:
                    workouts = json.load(f)

            self.assertEqual(0, len(workouts), "Expected 0 workouts for invalid date")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_record_workout_invalid_time(self):
        test_file = "test_invalid_time.json"

        replace_filename(test_file)

        try:
            input = "C001\nrunning\n2024-01-15\n25:99\n30\n5000\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            record_workout(reader, repo)

            workouts = []
            if os.path.exists(test_file):
                with open(test_file) as f:
                    workouts = json.load(f)

            self.assertEqual(0, len(workouts), "Expected 0 workouts for invalid time")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_record_workout_multiple_workouts(self):
        test_file = "test_multiple.json"

        replace_filename(test_file)

        try:
            repo = WorkoutRepository()

            input1 = "C001\nwalking\n2024-01-15\n08:00\n20\n2000\n"
            reader1 = io.StringIO(input1)
            record_workout(reader1, repo)

            input2 = "C002\ncycling\n2024-01-16\n09:00\n45\n15000\n"
            reader2 = io.StringIO(input2)
            record_workout(reader2, repo)

            with open(test_file) as f:
                workouts = json.load(f)

            self.assertEqual(2, len(workouts), "Expected 2 workouts")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_list_workouts_success(self):
        test_file = "test_list.json"

        replace_filename(test_file)

        try:
            workouts = [
                {"customerId": "C001", "type": "running", "date": "2024-01-15", "time": "08:00", "duration": 30, "distance": 5000},
                {"customerId": "C002", "type": "walking", "date": "2024-01-16", "time": "09:00", "duration": 20, "distance": 2000},
                {"customerId": "C001", "type": "cycling", "date": "2024-01-17", "time": "10:00", "duration": 45, "distance": 15000},
            ]

            with open(test_file, "w") as f:
                json.dump(workouts, f, indent=2)

            input = "C001\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            buf = io.StringIO()
            old_stdout = sys.stdout
            sys.stdout = buf

            list_workouts(reader, repo)

            sys.stdout = old_stdout
            output = buf.getvalue()

            self.assertIn("Running", output, "Expected output to contain 'Running'")
            self.assertIn("Cycling", output, "Expected output to contain 'Cycling'")
            self.assertIn("2024-01-15", output, "Expected output to contain date 2024-01-15")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_list_workouts_no_workouts_found(self):
        test_file = "test_list_empty.json"

        replace_filename(test_file)

        try:
            workouts = [
                {"customerId": "C001", "type": "running", "date": "2024-01-15", "time": "08:00", "duration": 30, "distance": 5000},
            ]

            with open(test_file, "w") as f:
                json.dump(workouts, f, indent=2)

            input = "C999\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            buf = io.StringIO()
            old_stdout = sys.stdout
            sys.stdout = buf

            list_workouts(reader, repo)

            sys.stdout = old_stdout
            output = buf.getvalue()

            self.assertIn("No workouts found", output, "Expected 'No workouts found' message")
        finally:
            replace_filename("workouts.json")
            if os.path.exists(test_file):
                os.remove(test_file)

    def test_list_workouts_file_not_exists(self):
        test_file = "nonexistent_list.json"

        replace_filename(test_file)

        try:
            input = "C001\n"
            reader = io.StringIO(input)
            repo = WorkoutRepository()

            buf = io.StringIO()
            old_stdout = sys.stdout
            sys.stdout = buf

            list_workouts(reader, repo)

            sys.stdout = old_stdout
            output = buf.getvalue()

            self.assertIn("No workouts found", output, "Expected 'No workouts found' message when file doesn't exist")
        finally:
            replace_filename("workouts.json")


if __name__ == "__main__":
    unittest.main()
