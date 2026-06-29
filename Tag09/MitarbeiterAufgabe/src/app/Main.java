package app;

/*
DROP DATABASE IF EXISTS firmenverwaltung;
CREATE DATABASE firmenverwaltung;

USE firmenverwaltung;

CREATE TABLE IF NOT EXISTS mitarbeiter (
    mitarbeiternummer VARCHAR(50) PRIMARY KEY,
    email VARCHAR(150) UNIQUE,
    pin_hash VARBINARY(255), -- Der gehashte PIN als Byte-Array
    vorname VARCHAR(100),
    nachname VARCHAR(100),
    einstellungsjahr INT,
    einstellungsmonat INT
);
 */


public class Main {
    public static void main(String[] args) {
        System.out.println("--- Starte vollautomatischen 2-Stufen-Login-Test ---\n");

        String email = "erika.m@firma.de";

        // 1. Mitarbeiter registrieren und den frisch generierten PIN direkt abfangen
        String erikasKlartextPin = Mitarbeiter.registerEmployee("Erika", "Mustermann", email, 2026, 6);
        if (erikasKlartextPin == null) {
            System.out.println("Registrierung in der Datenbank fehlgeschlagen!");
            return;
        }

        System.out.println("\n--- Starte Login-Simulationen ---");

        // Test A: Fehlgeschlagener Vor-Check (Falsche Prüfzahl '9' erzwungen)
        String manipuliertePin = "123459";
        System.out.println("Versuch 1: Login mit falschem PIN (" + manipuliertePin + ")...");
        Mitarbeiter loginFehlgeschlagen = Mitarbeiter.verifyLogin(email, manipuliertePin);
        if (loginFehlgeschlagen == null) {
            System.out.println("Ergebnis: Zugriff erfolgreich blockiert.\n");
        }

        // Test B: Erfolgreicher Login (Der PIN wird vollautomatisch ohne Tippfehler übergeben)
        System.out.println("Versuch 2: Login mit dem vom System zurückgegebenen PIN (" + erikasKlartextPin + ")...");
        Mitarbeiter loginErfolgreich = Mitarbeiter.verifyLogin(email, erikasKlartextPin);
        if (loginErfolgreich != null) {
            System.out.println("Ergebnis: Login erfolgreich!");
            System.out.println("Willkommen zurück, " + loginErfolgreich.getVorname() + " " + loginErfolgreich.getNachname() + "!");
            System.out.println("Deine generierte ID lautet: " + loginErfolgreich.getMitarbeiternummer());
        } else {
            System.out.println("Ergebnis: Login fehlgeschlagen.");
        }
    }
}
