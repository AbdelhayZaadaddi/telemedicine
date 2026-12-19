#!/usr/bin/env python3
"""Run just before the demo: gives Imane Tazi an appointment with Dr Benali in 5 minutes.

The test data has fixed dates, so without this the doctor's agenda of today is empty.
Needs the application and the database running.  python3 tests/prepare_demo.py
"""
import datetime
import json

from scenario import Browser, sql

patient = Browser("i.tazi@mail.com")
doctor_id = int(sql("select id from utilisateur where email = 'k.benali@telemed.ma'"))

# Book through the application (next free Monday at 10:00), then move the appointment to today
today = datetime.date.today()
monday = today + datetime.timedelta(days=7 - today.weekday())
for week in range(10):
    slot = f"{monday + datetime.timedelta(weeks=week)}T10:00"
    if patient.book(doctor_id, slot, "Maux de gorge") == 201:
        break
else:
    raise SystemExit(f"Booking refused: {patient.status} {patient.page}")

appointment = json.loads(patient.body)["id"]
# date_creation was written by the application, so it gives the application's clock
time = sql(f"update rendez_vous set date_heure = date_trunc('minute', date_creation) + interval '5 minutes' "
           f"where id = {appointment} returning to_char(date_heure, 'HH24:MI')")
print(f"Ready: Imane Tazi has an appointment with Dr Benali today at {time}, to be confirmed by the doctor.")
print("The waiting room is already open and stays open for 25 minutes.")
