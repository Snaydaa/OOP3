package template;
// Importiert die Modell-Klassen für Artikel und Hersteller
import template.models.Artikel;
import template.models.Bestellposition;
import template.models.Hersteller;

// Importiert die Service-Klassen, welche die Logik zum Laden oder Verwalten der Daten enthalten
import template.models.services.*;

import java.sql.SQLOutput;

/**
 * Die Hauptklasse "Onlineshop" dient als Einstiegspunkt für die Anwendung.
 * Sie demonstriert das Laden von Hersteller- und Artikeldaten sowie deren anschließende Ausgabe.
 */
public class Onlineshop {

    /**
     * Die main-Methode steuert den Programmablauf.
     * Hinweis: In Standard-Java-Anwendungen ist diese normalerweise "public static void main(String[] args)".
     * Wenn du ein neueres Java-Feature (wie unbenannte Klassen/Instanz-Main-Methoden) oder ein spezielles
     * Framework nutzt, reicht diese minimalistische Form aus.
     */
    static void main() {

        /*
         * 1. DATEN INITIALISIEREN / LADEN
         * Es werden die statischen Methoden der Service-Klassen aufgerufen.
         * Diese Methoden befüllen vermutlich die internen Datenstrukturen (Maps/Listen)
         * in den Klassen "Hersteller" und "Artikel" (z. B. aus einer Datenbank oder einer Hardcoded-Liste).
         */
        HerstellerService.selectHersteller(); // Lädt alle Herstellerdaten
        //ArtikelService.selectArtikel();       // Lädt alle Artikeldaten
        //KundeService.selectKunde();
        //AdresseService.selectAdresse();
        //BestellungService.selectBestellung();
        //BestellpositionService.selectBestellposition();

        System.out.println("--- Registrierte Hersteller ---");
        /*
         * 2. AUSGABE DER HERSTELLER
         * Hier wird eine For-Each-Schleife verwendet.
         * Sie iteriert über alle Werte (values()) der Map oder Collection 'hersteller',
         * die als statisches Attribut in der Klasse 'Hersteller' hinterlegt ist.
         * Bei jedem Durchlauf wird das aktuelle Hersteller-Objekt 'h' über System.out.println(h) ausgegeben.
         * Dabei wird automatisch die toString()-Methode der Klasse 'Hersteller' aufgerufen.
         */
        /*
        for(Hersteller h : Hersteller.hersteller.values()){
            System.out.println(h); // Gibt die String-Repräsentation des Herstellers aus
        }

         */
       // System.out.println("\n--- Verfügbare Artikel ---");
        /*
         * 3. AUSGABE DER ARTIKEL
         * Analog zu den Herstellern wird hier über alle Werte der statischen Collection/Map
         * 'artikel' in der Klasse 'Artikel' iteriert.
         * Jedes Artikel-Objekt 'a' wird auf der Konsole ausgegeben (nutzt ebenfalls die toString()-Methode).
         */
        /*
        for(Artikel a : Artikel.artikel.values()){
            System.out.println(a); // Gibt die String-Repräsentation des Artikels aus
        }
        */

        /*
        for(Bestellposition bp : Bestellposition.bestellpositionen){
            System.out.println(bp);
        }
         */

       // HerstellerService.createHersteller("IHK");

        System.out.println("Ausgabe aktuelle Hersteller: ");

// Iteriert über alle aktuell im Speicher (in der Map) vorhandenen Hersteller und gibt sie aus
        for(Hersteller h : Hersteller.hersteller.values()){
            System.out.println(h); // Ruft automatisch die toString()-Methode des Herstellers auf
        }

// 2. HERSTELLER SUCHEN
// Deklariert eine Variable, um den gefundenen Hersteller zwischenzuspeichern. Initial auf 'null'.
        Hersteller hersteller = null;

        /*
         * Schleife durchläuft alle Hersteller, um das Objekt mit der Nummer 4 zu finden.
         * Hinweis: Da 'Hersteller.hersteller' vermutlich eine Map ist (z. B. Map<Integer, Hersteller>),
         * könnte man dieses Objekt theoretisch auch direkt und ohne Schleife via
         * 'Hersteller.hersteller.get(4)' abfragen.
         */
        for(Hersteller h : Hersteller.hersteller.values()){
            if(h.getNummer() == 4){ // Prüft, ob die Nummer des aktuellen Herstellers gleich 4 ist
                hersteller = h;     // Speichert das gefundene Hersteller-Objekt in der Variable
                break;              // Bricht die Schleife vorzeitig ab, da der Hersteller gefunden wurde
            }
        }

// 3. DATENBANK-UPDATE UND ERNEUTE AUSGABE
        /*
         * Ruft die statische Methode 'updateHersteller' der Service-Klasse auf.
         * Parameter: Das gefundene Hersteller-Objekt, der Spaltenname ("name") und der neue Wert ("Hallo").
         * Die Methode gibt vermutlich einen Wahrheitswert (boolean) zurück:
         * 'true' bei Erfolg, 'false' bei einem Fehler.
         */
        if(HerstellerService.updateHersteller(hersteller, "name", "Hallo")){

            // Wenn das Update in der Datenbank erfolgreich war, wird diese Bestätigung ausgegeben
            System.out.println("Name wurde aktualisiert");

            /*
             * 4. ZWEITE AUSGABE (SOLL-ZUSTAND)
             * Gibt alle Hersteller erneut aus, um das aktualisierte Ergebnis auf der Konsole zu prüfen.
             * WICHTIG: Damit hier "Hallo" steht, muss die Methode 'updateHersteller' das Objekt
             * im Speicher (das 'hersteller'-Objekt selbst) ebenfalls aktualisiert haben,
             * nicht nur die Zeile in der MySQL-Datenbank!
             */
            for(Hersteller h : Hersteller.hersteller.values()){
                System.out.println(h);
            }
        }
    }
}
