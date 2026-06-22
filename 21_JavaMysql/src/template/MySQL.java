package template;

// Importiert den MySQL-spezifischen Treiber für das Verbindungs-Pooling / Datenquellen-Management
import com.mysql.cj.jdbc.MysqlDataSource;

// Importiert die Standard-JDBC-Klassen für die Verbindung und Fehlerbehandlung
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Die Klasse "MySQL" verwaltet die Verbindungskonfiguration und stellt
 * Datenbankverbindungen über eine MysqlDataSource bereit.
 * Sie verwendet das Singleton-Muster, um eine mehrfache Instanziierung zu verhindern.
 */
public class MySQL {

    /*
     * SINGLETON-INSTANZ:
     * Hält die einzige, statische Instanz dieser Klasse. Sie ist anfangs 'null'
     * und wird erst beim ersten Aufruf von getInstance() erstellt (Lazy Loading).
     */
    private static MySQL instance = null;

    // Die eigentliche Datenquelle von MySQL, die die Verbindungen (Connections) erzeugt und verwaltet
    private final MysqlDataSource dataSource = new MysqlDataSource();

    // Standard-Verbindungsdaten für die lokale MySQL-Datenbank (XAMPP / MAMP Standard-Setup)
    private String connectionString = "jdbc:mysql://127.0.0.1:3306/onlineshop";
    private String user = "root";
    private String password = "";

    /**
     * Ermöglicht es, den Connection-String nachträglich (z.B. für Server-Wechsel) zu ändern.
     * Aktualisiert direkt die unterliegende Datenquelle.
     */
    public void setConnectionString(String connectionString){
        this.connectionString = connectionString;
        dataSource.setUrl(connectionString);
    }

    /**
     * Ermöglicht es, den Datenbank-Benutzernamen nachträglich zu ändern.
     */
    public void setUser(String user){
        this.user = user;
        dataSource.setUser(user);
    }

    /**
     * Ermöglicht es, das Datenbank-Passwort nachträglich zu ändern.
     */
    public void setPassword(String password){
        this.password = password;
        dataSource.setPassword(password);
    }

    /**
     * PRIVATER KONSTRUKTOR (Kern des Singleton-Musters):
     * Verhindert, dass andere Klassen mit 'new MySQL()' eine neue Instanz erzeugen können.
     * Initialisiert beim internen Aufruf die DataSource mit den Standard-Zugangsdaten.
     */
    private MySQL(){
        dataSource.setUser(user);
        dataSource.setPassword(password);
        dataSource.setUrl(connectionString);
    }

    /**
     * Liefert die einzige Instanz dieser Klasse zurück.
     * Falls sie noch nicht existiert (beim allerersten Aufruf), wird sie erzeugt.
     * * @return Die synchrone, globale Instanz der MySQL-Klasse.
     */
    public static MySQL getInstance(){
        if(instance == null) {
            instance = new MySQL(); // Einmalige Instanziierung
        }
        return instance;
    }

    /**
     * Statische Hilfsmethode, die von überall im Programm aufgerufen werden kann
     * (z. B. in deinen Services über `MySQL.getConnection()`).
     * * Sie holt sich im Hintergrund die Singleton-Instanz und fordert von deren
     * Datenquelle eine aktive Verbindung zur Datenbank an.
     * * @return Ein einsatzbereites Connection-Objekt.
     * @throws SQLException Falls die Datenbank nicht erreichbar ist oder die Zugangsdaten falsch sind.
     */
    public static Connection getConnection() throws SQLException {
        return getInstance().dataSource.getConnection();
    }

}