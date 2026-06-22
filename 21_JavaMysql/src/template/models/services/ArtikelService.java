package template.models.services; // Definiert den Package-Pfad für die Service-Klassen.

// Importiert die eigene MySQL-Verbindungsklasse sowie die benötigten Modell-Klassen
import template.MySQL;
import template.models.Artikel;
import template.models.Hersteller;

// Importiert Standard-Java-Bibliotheken für SQL-Datenbanken und präzise Geldbeträge
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Die Klasse "ArtikelService" ist für die Datenzugriffslogik (DAO-Muster) der Artikel zuständig.
 * Sie lädt die Artikeldaten aus einer MySQL-Datenbank und überführt sie in Java-Objekte.
 */
public class ArtikelService {

    /**
     * Lädt alle Artikel aus der Datenbank, verknüpft sie mit dem jeweiligen Hersteller
     * und instanziiert die entsprechenden Artikel-Objekte.
     */
    public static void selectArtikel(){

        /*
         * try-with-resources Block:
         * Garantiert, dass die Ressourcen (Connection und Statement) nach Ablauf des Blocks
         * automatisch geschlossen werden, selbst wenn ein Fehler (Exception) auftritt. Das verhindert Speicherlecks.
         */
        try(Connection connection = MySQL.getConnection(); // Baut die Verbindung zur MySQL-Datenbank auf
            Statement statement = connection.createStatement()){ // Erstellt ein Statement-Objekt zur Ausführung von SQL-Befehlen

            // Führt die SQL-Abfrage aus und speichert das Ergebnis im ResultSet 'rs'
            ResultSet rs = statement.executeQuery("SELECT * FROM artikel");

            /*
             * Die while-Schleife läuft so lange, wie 'rs.next()' true zurückgibt.
             * .next() springt in die jeweils nächste Zeile des Datenbauergebnisses.
             */
            while(rs.next()){
                // Liest die Werte der aktuellen Zeile anhand der Spaltennamen aus
                int nummer = rs.getInt("nummer");               // Holt die Artikelnummer (INT)
                String bezeichnung = rs.getString("bezeichnung"); // Holt den Artikelnamen (VARCHAR)
                BigDecimal preis = rs.getBigDecimal("preis");   // Holt den Preis (DECIMAL / präzise Fließkommazahl)

                /*
                 * FREMDSCHLÜSSEL / BEZIEHUNG AUFLÖSEN:
                 * Liest die Hersteller-ID aus der aktuellen Artikel-Zeile aus (rs.getInt("hersteller")).
                 * Nutzt diese ID, um das bereits existierende Hersteller-Objekt aus der statischen Map
                 * 'Hersteller.hersteller' zu holen.
                 * WICHTIG: Damit das funktioniert, MUSS 'HerstellerService.selectHersteller()'
                 * unbedingt VOR dieser Methode aufgerufen worden sein!
                 */
                Hersteller hersteller = Hersteller.hersteller.get(rs.getInt("hersteller"));

                /*
                 * OBJEKT-ERSTELLUNG:
                 * Erstellt ein neues Artikel-Objekt mit den ausgelesenen Daten.
                 * Der Konstruktor der Klasse 'Artikel' sorgt vermutlich intern (automatisch) dafür,
                 * dass sich das neu erstellte Objekt selbst in die statische Map 'Artikel.artikel' einträgt.
                 * Deswegen ist hier keine Zuweisung an eine Variable (wie z. B. 'Artikel a = new ...') nötig.
                 */
                new Artikel(nummer, bezeichnung, preis, hersteller);
            }

        } catch(SQLException e) {
            // Fängt SQL-Fehler ab (z.B. falsche Zugangsdaten, Tabelle existiert nicht)
            // und gibt den Fehlerpfad (Stacktrace) in der Konsole aus.
            e.printStackTrace();
        }
    }
}