import json

from workout import Workout

filename = "workouts.json"


class WorkoutRepository:

    def save(self, workout):
        workouts = []
        try:
            with open(filename) as f:
                for w in json.load(f):
                    workouts.append(w)
        except:
            pass

        workouts.append({
            "customerId": workout.customer_id,
            "type": workout.type,
            "date": workout.date,
            "time": workout.time,
            "duration": workout.duration,
            "distance": workout.distance,
        })

        try:
            with open(filename, "w") as f:
                json.dump(workouts, f, indent=2)
        except:
            pass

        return None

    def fetch(self, customerId):
        try:
            f = open(filename)
        except:
            return []

        workouts = json.load(f)
        f.close()

        customer_workouts = []
        for w in workouts:
            if w["customerId"] == customerId:
                customer_workouts.append(Workout(w["customerId"], w["type"], w["date"], w["time"], w["duration"], w["distance"]))

        return customer_workouts
