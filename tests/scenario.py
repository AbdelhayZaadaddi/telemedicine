#!/usr/bin/env python3
"""End-to-end scenario: a new patient goes from signup to the PDF of the prescription.

Needs the application running on WildFly and the database container (docker compose up -d),
with the demo data of db/telemedicine.sql. Run it from anywhere:  python3 tests/scenario.py
It deletes everything it created, even when a step fails.
"""
import datetime
import html
import http.cookiejar
import json
import re
import subprocess
import urllib.error
import urllib.parse
import urllib.request

URL = "http://localhost:8080/telemedicine"
PASSWORD = "Demo1234"  # password of the demo accounts
DOCTOR = "k.benali@telemed.ma"
OTHER_PATIENT = "i.tazi@mail.com"
NEW_PATIENT = "scenario.test@example.com"


def sql(query):
    """Used only to prepare, check and clean the data."""
    command = ["docker", "exec", "telemedicine-postgres",
               "psql", "-U", "telemedicine", "-d", "telemedicine", "-tAqc", query]
    return subprocess.run(command, capture_output=True, text=True, check=True).stdout.strip()


class Browser:
    """One user with their own session cookie."""

    def __init__(self, email=None):
        cookies = urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar())
        self.opener = urllib.request.build_opener(cookies)
        if email:
            self.get("/login.xhtml")
            self.submit("loginForm", "loginForm:submit",
                        {"loginForm:email": email, "loginForm:password": PASSWORD})

    def get(self, path, data=None, headers=None):
        request = urllib.request.Request(URL + path, data, headers or {})
        try:
            response = self.opener.open(request)
        except urllib.error.HTTPError as error:
            response = error
        self.status = response.getcode()
        self.path = response.geturl()[len(URL):]
        self.body = response.read()
        self.page = self.body.decode(errors="replace")
        return self.status

    def submit(self, form, button, fields=None):
        """Posts a JSF form of the current page, like a click on one of its buttons."""
        view_state = re.search(r'name="jakarta.faces.ViewState"[^>]*value="([^"]*)"', self.page).group(1)
        data = {form: form, button: "x", "jakarta.faces.ViewState": html.unescape(view_state)}
        data.update(fields or {})
        return self.get(self.path, urllib.parse.urlencode(data).encode())

    def click(self, form, label, fields=None):
        for tag in re.findall(r'<input[^>]*type="submit"[^>]*>', self.page):
            if html.unescape(re.search(r'value="([^"]*)"', tag).group(1)) == label:
                return self.submit(form, re.search(r'name="([^"]*)"', tag).group(1), fields)
        raise AssertionError(f"no button '{label}' on {self.path}")

    def book(self, doctor_id, when, reason):
        """REST API: returns the HTTP status."""
        body = json.dumps({"medecinId": doctor_id, "dateHeure": when, "motif": reason}).encode()
        return self.get("/api/rendez-vous", body, {"Content-Type": "application/json"})


def check(label, condition):
    if not condition:
        raise AssertionError(label)
    print("  OK  ", label)


def clean():
    patient = f"(select id from utilisateur where email = '{NEW_PATIENT}')"
    appointments = f"(select id from rendez_vous where patient_id in {patient})"
    consultations = f"(select id from consultation where rendez_vous_id in {appointments})"
    sql(f"delete from ordonnance where consultation_id in {consultations};"
        f"delete from consultation where id in {consultations};"
        f"delete from rendez_vous where id in {appointments};"
        f"delete from utilisateur where email = '{NEW_PATIENT}';")


def scenario():
    print("1. Signup")
    visitor = Browser()
    visitor.get("/inscription.xhtml")
    values = {"prenom": "Test", "nom": "Scenario", "email": NEW_PATIENT, "telephone": "",
              "dateNaissance": "1990-05-10", "sexe": "F", "adresse": "", "ville": "",
              "motDePasse": PASSWORD, "confirmation": PASSWORD}
    visitor.submit("inscriptionForm", "inscriptionForm:submit",
                   {"inscriptionForm:" + name: value for name, value in values.items()})
    patient_id = sql(f"select id from utilisateur where email = '{NEW_PATIENT}'")
    check("account created", patient_id)
    check("medical record created with it",
          sql(f"select count(*) from dossier_medical where patient_id = {patient_id}") == "1")

    print("2. Booking (REST API)")
    patient = Browser(NEW_PATIENT)
    other = Browser(OTHER_PATIENT)
    doctor = Browser(DOCTOR)
    doctor_id = int(sql(f"select id from utilisateur where email = '{DOCTOR}'"))
    # Dr Benali works on Monday mornings: take the next Monday at 09:40
    today = datetime.date.today()
    monday = today + datetime.timedelta(days=7 - today.weekday())
    slot = f"{monday}T09:40"
    check("slot booked (201)", patient.book(doctor_id, slot, "Toux") == 201)
    appointment = json.loads(patient.body)["id"]
    check("double booking refused (400 or 409)", other.book(doctor_id, slot, "Fièvre") in (400, 409))

    print("3. Confirmation and waiting room")
    # We cannot wait until Monday: move the appointment to 5 minutes from now.
    # date_creation was written by the application, so it gives the application's clock.
    sql(f"update rendez_vous set date_heure = date_trunc('minute', date_creation) + interval '5 minutes' "
        f"where id = {appointment}")
    doctor.get("/medecin/agenda.xhtml")
    check("doctor's agenda of today holds only this appointment to confirm",
          doctor.page.count('value="Confirmer"') == 1)
    doctor.click("agendaForm", "Confirmer")
    check("appointment confirmed",
          sql(f"select statut from rendez_vous where id = {appointment}") == "CONFIRME")
    patient.get(f"/patient/salle-attente.xhtml?rdv={appointment}")
    patient.submit("attenteForm", "attenteForm:rejoindre")
    state = f"select statut from salle_attente where rendez_vous_id = {appointment}"
    check("patient is waiting", sql(state) == "EN_ATTENTE")

    print("4. Call and consultation")
    doctor.get("/medecin/agenda.xhtml")
    doctor.click("agendaForm", "Appeler")
    check("patient called", sql(state) == "APPELE")
    patient.get(f"/patient/salle-attente.xhtml?rdv={appointment}")
    patient.submit("attenteForm", "attenteForm:entrer")
    check("patient entered the consultation", "Ouvrir la visio" in patient.page)
    doctor.get(f"/medecin/consultation.xhtml?rdv={appointment}")
    doctor.submit("compteRenduForm", "compteRenduForm:enregistrer",
                  {"compteRenduForm:diagnostic": "Rhume", "compteRenduForm:texte": "Repos."})
    check("report saved", sql(f"select diagnostic from consultation where rendez_vous_id = {appointment}") == "Rhume")

    print("5. Prescription and PDF")
    doctor.get(f"/medecin/ordonnance.xhtml?rdv={appointment}")
    medicine = sql("select min(id) from medicament")
    doctor.click("ordonnanceForm", "Ajouter", {"ordonnanceForm:medicament": medicine})
    # The inputs of the line, in page order: dosage, days, quantity, instructions
    inputs = [tag for tag in re.findall(r'<input[^>]*type="text"[^>]*>', doctor.page) if "recherche" not in tag]
    names = [re.search(r'name="([^"]*)"', tag).group(1) for tag in inputs]
    doctor.click("ordonnanceForm", "Signer et émettre",
                 dict(zip(names, ["1 comprimé matin et soir", "5", "1", ""])))
    prescription = sql(f"select o.id from ordonnance o join consultation c on c.id = o.consultation_id "
                       f"where c.rendez_vous_id = {appointment}")
    check("prescription signed", prescription)
    doctor.get("/medecin/agenda.xhtml")
    doctor.click("agendaForm", "Terminer")
    check("appointment finished",
          sql(f"select statut from rendez_vous where id = {appointment}") == "TERMINE")
    patient.get(f"/ordonnances/pdf?id={prescription}")
    check("patient downloads the PDF", patient.status == 200 and patient.body.startswith(b"%PDF"))

    print("6. Access control")
    check("another patient cannot download it", other.get(f"/ordonnances/pdf?id={prescription}") == 403)
    first_prescription = sql("select min(id) from ordonnance")
    check("the new patient cannot read another patient's prescription",
          patient.get(f"/ordonnances/pdf?id={first_prescription}") == 403)
    check("a patient cannot open the doctor's view of a record",
          patient.get("/medecin/dossier.xhtml?patient=3") == 403)
    check("the doctor reads their weekly slots through the API",
          doctor.get("/api/medecin/disponibilites") == 200)
    check("a patient cannot use the doctor's API",
          patient.get("/api/medecin/disponibilites") == 403)


if __name__ == "__main__":
    clean()  # in case a previous run was interrupted
    try:
        scenario()
        print("Scenario passed")
    finally:
        clean()
