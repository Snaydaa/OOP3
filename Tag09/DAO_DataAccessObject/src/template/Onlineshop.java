package template;

/*
Zusammengearbeitet wird dabei nach einer festen Struktur. Die Schichten teilen sich die Aufgaben so auf:

    Die Model-Klasse (Hersteller): Sie ist ein reiner Datenhalter (oft POJO genannt). Sie weiß weder etwas von einer
    Datenbank noch von der Geschäftslogik.

    Das DAO-Interface (HerstellerDao): Es ist der „Vertrag“. Es legt fest, welche Datenbank-Aktionen erlaubt sind.

    Die DAO-Implementierung (HerstellerDaoImpl): Sie ist der Handwerker. Nur hier steht der eigentliche SQL-Code und
    die Verbindung zur MySQL-Datenbank.

    Die Service-Klasse (HerstellerService): Sie ist der Chef/Koordinator. Sie steuert die Anwendung, kennt das
    Interface und entscheidet, wann Daten geladen, gespeichert oder im Speicher (Map) aktualisiert werden.
    Sie sieht aber niemals nackten SQL-Code.
 */


import template.models.Hersteller;
import template.models.HerstellerService;

import java.util.Map;

public class Onlineshop {
    static void main() {
        System.out.println("--- Starte Onlineshop-Applikation ---");

        // 1. SCHRITT: Alle vorhandenen Hersteller aus der Datenbank laden
        System.out.println("\n[INFO] Lade Hersteller aus der Datenbank...");
        HerstellerService.selectHersteller();

        // Überprüfen, ob die Daten in der statischen Map des Models gelandet sind
        System.out.println("Aktuelle Hersteller im Speicher:");
        printHerstellerMap(Hersteller.hersteller);


        // 2. SCHRITT: Einen neuen Hersteller hinzufügen
        System.out.println("\n[INFO] Erstelle neuen Hersteller 'MusicABC Inc.'...");
        Hersteller neuerHersteller = HerstellerService.createHersteller("MusicABC Inc.");

        if (neuerHersteller != null) {
            System.out.println("Erfolgreich angelegt: " + neuerHersteller);
        }

        // Erneut prüfen: Der neue Hersteller sollte jetzt in der Map sein
        System.out.println("Hersteller im Speicher nach dem Einfügen:");
        printHerstellerMap(Hersteller.hersteller);

        System.out.println("\n--- HERSTELLER AUSWÄHLEN BEISPIEL ---");

        // 3. SCHRITT Hersteller auswählen per ID
        // Angenommen, wir wollen den Hersteller mit der ID 2 auswählen:
        int gesuchteNummer = 4;

        System.out.println("[INFO] Versuche, Hersteller mit ID " + gesuchteNummer + " auszuwählen...");
        Hersteller gewaehlterHersteller = HerstellerService.findHersteller(gesuchteNummer);

        if (gewaehlterHersteller != null) {
            System.out.println("Erfolgreich ausgewählt!");
            System.out.println("-> Name des Herstellers: " + gewaehlterHersteller.getName());
            System.out.println("-> Komplette Objektdaten: " + gewaehlterHersteller);
        } else {
            System.out.println("Fehler: Ein Hersteller mit der ID " + gesuchteNummer + " existiert nicht.");
        }


        // 4. SCHRITT: Einen bestehenden Hersteller aktualisieren
        if (gewaehlterHersteller != null) {
            System.out.println("\n[INFO] Benenne '"+ gewaehlterHersteller.getName()+"' um in 'Ultimate Hardware Ltd.'...");

            // Wir übergeben das Objekt, das Attribut ("name") und den neuen Wert
            boolean updateErfolgreich = HerstellerService.updateHersteller(
                    gewaehlterHersteller,
                    "name",
                    "Ultimate Hardware Ltd."
            );

            if (updateErfolgreich) {
                System.out.println("Update in der Datenbank und im Speicher war erfolgreich!");
            } else {
                System.out.println("Fehler beim Update.");
            }

            // Letzter Check: Ist der Name in der statischen Map aktualisiert?
            System.out.println("Hersteller im Speicher nach dem Update:");
            printHerstellerMap(Hersteller.hersteller);
        }
    }


    /**
     * Kleine Hilfsmethode, um den aktuellen Inhalt der statischen Map sauber auszugeben.
     */
    private static void printHerstellerMap(Map<Integer, Hersteller> map) {
        if (map.isEmpty()) {
            System.out.println(" -> (Keine Hersteller vorhanden)");
        } else {
            for (Hersteller h : map.values()) {
                System.out.println(" -> ID: " + h.getNummer() + " | Name: " + h.getName());
            }
        }
    }

}
