package template.models.services; // Definiert das Package, in dem sich dieser Service befindet.

// Importiert die eigene MySQL-Verbindungsklasse sowie das passende Datenmodell
import template.MySQL;
import template.models.Hersteller;

// Importiert die notwendigen Klassen aus dem Java-Standard-SQL-Package
import java.sql.*;

/**
 * Die Klasse "HerstellerService" übernimmt die Datenbankzugriffe für die Hersteller.
 * Sie liest die Datensätze aus der Tabelle "hersteller" und wandelt sie in Java-Objekte um.
 */
public class HerstellerService {

    /**
     * Ruft alle Hersteller aus der MySQL-Datenbank ab und initialisiert
     * für jeden Datensatz ein entsprechendes Hersteller-Objekt.
     */
    public static void selectHersteller(){

        /*
         * try-with-resources Block:
         * Öffnet die Verbindung (Connection) und das SQL-Statement.
         * Nach dem Verlassen des Blocks (egal ob erfolgreich oder durch einen Fehler)
         * werden diese Ressourcen automatisch geschlossen, um Speicherlecks zu verhindern.
         */
        try(Connection connection = MySQL.getConnection(); // Holt eine aktive Verbindung zur Datenbank
            Statement statement = connection.createStatement()){ // Erstellt ein Objekt, um SQL-Befehle zu senden

            // Sendet die SQL-Abfrage an die DB und speichert das Ergebnis im ResultSet 'rs'
            ResultSet rs = statement.executeQuery("SELECT * FROM hersteller");

            /*
             * Die while-Schleife geht das Abfrageergebnis Zeile für Zeile durch.
             * 'rs.next()' springt zur nächsten Zeile und gibt 'false' zurück, wenn das Ende erreicht ist.
             */
            while(rs.next()){
                // Spaltenwerte der aktuellen Zeile anhand ihrer Namen auslesen
                int nummer = rs.getInt("nummer"); // Liest die ID/Nummer des Herstellers aus (Typ: INT)
                String name = rs.getString("name"); // Liest den Namen des Herstellers aus (Typ: VARCHAR/String)

                /*
                 * OBJEKT-ERSTELLUNG:
                 * Hier wird ein neues Hersteller-Objekt instanziiert.
                 * Genau wie beim Artikel wird das Objekt keiner Variablen zugewiesen. Der Konstruktor
                 * von "Hersteller" sorgt intern selbst dafür, dass sich das Objekt in die statische
                 * Map (Hersteller.hersteller) einträgt, damit es später im Onlineshop und im
                 * ArtikelService via 'Hersteller.hersteller.get(id)' abrufbar ist.
                 */
                new Hersteller(nummer, name);
            }

        } catch (SQLException e) {
            // Fängt Fehler bei der Datenbankkommunikation ab und gibt den
            // Fehlerpfad (Stacktrace) zur Fehlersuche in der Konsole aus.
            e.printStackTrace();
        }
    }

    /**
     * Erstellt einen neuen Hersteller in der Datenbank und gibt das fertig instanziierte
     * Java-Objekt (inklusive der von der Datenbank vergebenen ID) zurück.
     * * @param name Der Name des neu anzulegenden Herstellers.
     * @return Das erzeugte Hersteller-Objekt oder 'null', falls ein Fehler auftrat.
     */
    public static Hersteller createHersteller(String name){
        Hersteller h = null; // Platzhalter für das Rückgabe-Objekt

        /*
         * try-with-resources Block:
         * Bereitet das SQL-Statement für das Einfügen vor.
         * Das Flag "Statement.RETURN_GENERATED_KEYS" ist essenziell: Es weist MySQL an,
         * die automatisch generierte ID (AUTO_INCREMENT) nach dem Insert an Java zurückzugeben.
         */
        try(Connection connection = MySQL.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO hersteller (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)){

            // Setzt den Namen für das erste Fragezeichen '?' im SQL-Befehl
            statement.setString(1, name);

            // Führt den INSERT-Befehl in der Datenbank aus
            statement.executeUpdate();

            /*
             * AUTO-ID AUSLESEN:
             * Holt die von der Datenbank neu erzeugte ID (Primärschlüssel).
             * getGeneratedKeys() liefert ein ResultSet, das die generierte(n) ID(s) enthält.
             */
            ResultSet rs = statement.getGeneratedKeys();
            if(rs.next()){
                int nummer = rs.getInt(1); // Holt die ID aus der ersten Spalte des Ergebnis-Zeigers

                /*
                 * Erst wenn die ID aus der DB bekannt ist, wird das Java-Objekt instanziiert.
                 * Wie zuvor trägt sich dieses Objekt im Konstruktor vermutlich selbst in die Map ein.
                 */
                h = new Hersteller(nummer, name);
            }

        } catch(SQLException e) {
            // Gibt im Fehlerfall den Stacktrace aus (z.B. Verbindung verloren, Spalte existiert nicht)
            e.printStackTrace();
        }

        return h; // Gibt den Hersteller (oder null) an den Aufrufer zurück
    }

    /**
     * Aktualisiert ein bestimmtes Attribut (eine Spalte) eines Herstellers in der Datenbank.
     * * @param hersteller Das betroffene Hersteller-Objekt, das aktualisiert werden soll.
     * @param attribut   Der Name der Tabellenspalte, die geändert werden soll (z. B. "name").
     * @param wert       Der neue Wert, der eingetragen werden soll (flexibel als Object).
     * @return 'true', wenn genau ein Datensatz aktualisiert wurde, sonst 'false'.
     */
    public static boolean updateHersteller(Hersteller hersteller, String attribut, Object wert){

        /*
         * HINWEIS ZUM SQL-STRING:
         * Der Spaltenname ("+attribut+") wird per String-Verkettung direkt in den SQL-Befehl eingebaut.
         * Das ist notwendig, da SQL-Platzhalter (?) über PreparedStatements NUR für Werte (Daten)
         * verwendet werden können, NIEMALS für Struktur-Elemente wie Tabellen- oder Spaltennamen.
         */
        try(Connection connection = MySQL.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "UPDATE hersteller SET " + attribut + " = ? WHERE nummer = ?")){

            // Setzt den neuen Wert für das erste Fragezeichen (Datentyp wird automatisch erkannt)
            statement.setObject(1, wert);

            // Setzt die ID des Herstellers für das zweite Fragezeichen
            statement.setInt(2, hersteller.getNummer());

            /*
             * executeUpdate() führt das UPDATE aus und gibt die Anzahl der betroffenen Zeilen zurück.
             * Da die ID eindeutig ist, sollte 'anzahl' im Erfolgsfall genau 1 sein.
             */
            int anzahl = statement.executeUpdate();

            /*
             * NEULADEN DER DATEN:
             * Ruft die Methode selectHersteller() auf, um alle Hersteller komplett neu aus der DB
             * zu laden und die statischen Maps im Speicher zu aktualisieren.
             * Dadurch wird auch das Java-Objekt im Speicher auf den neuesten Stand gebracht.
             */
            selectHersteller();

            // Gibt 'true' zurück, wenn exakt 1 Zeile geändert wurde
            return anzahl == 1;

        } catch (SQLException e) {
            e.printStackTrace();
            return false; // Gibt bei einem Fehler 'false' zurück
        }
    }
}