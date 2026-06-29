package app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// 10 Punkte für das Öffnen und Schließen der MySQL Verbindungen im Try-Catch
/**
 * Eine Klasse, die für die Verwaltung der Connection zuständig ist.
 */
public class MySQL
{

    private static String URL = "jdbc:mysql://localhost:3306/firmenverwaltung";
    private static String USER = "root";
    private static String PASSWORD = "";

    /**
     *  Setter für ConnectionString, damit wir die Klasse in anderen Programmen nutzen können und nur den ConnectionString austauschen müssen.
     */
    public static void setConnectionString(String connectionString)
    {
        MySQL.URL = connectionString;
    }

    /**
     * Erstellt und öffnet die Connection.
     * @return Das Connection-Objekt
     */
    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

}
