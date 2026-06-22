/*
CREATE DATABASE IF NOT EXISTS injection;

USE injection;

CREATE TABLE person (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL
);


 */

import java.sql.*;
import java.util.Scanner;

public class SQLInjection
{
    // Eine Sicherheitsvorkehrung im JDBC ist, dass über execute immer nur ein Statement ausgeführt werden kann.
    // Mit ?allowMultiQueries=true können wir unseren Test hier durchführen.
    private static final String connectionString = "jdbc:mysql://localhost:3306/injection?allowMultiQueries=true";
    // https://dev.mysql.com/doc/connector-j/8.0/en/connector-j-reference-configuration-properties.html

    public static void main(String[] args)
    {
        // Tabelle erstellen, da sie am Ende des Programmes durch die Injection gelöscht wird
        createTable();

        // Normale Daten einfügen
        String name = "Müller";

        insert(name);
        //insertParams(name);
        select();

        System.out.println("Weiter mit Return");
        new Scanner(System.in).nextLine();

        // Injection - Sie muss so formuliert sein, dass der SQL Befehl noch fehlerfrei ausgeführt werden kann
        name = "'); DROP TABLE person; SELECT ('";

        insert(name); // Der übergebene Parameter wird als Klartext in die Query gesteckt und ausgeführt.
        //insertParams(name); // Der übergebene Parameter wird als String über den SQL-Parameter in die Query gesteckt.

        select();

        // Stored-Procedures können auch zum Schutz vor Injections beitragen. Das können Sie gerne selbst ausprobieren.
    }

    private static void createTable()
    {
        String sql = "CREATE TABLE person (\n" +
                "    ID INT PRIMARY KEY AUTO_INCREMENT,\n" +
                "    name VARCHAR(100) NOT NULL\n" +
                ");";

        try (Statement statement =  DriverManager.getConnection(connectionString, "root", "").createStatement())
        {
            statement.execute(sql);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    // Insert ohne Parameter
    private static void insert(String name)
    {
        // Die Werte der Strings werden direkt in den SQL Befehl eingefügt:
        String sql = "INSERT INTO person (name) VALUES ('" + name + "')";

        try (Statement statement =  DriverManager.getConnection(connectionString, "root", "").createStatement())
        {
            System.out.println(sql);
            statement.executeUpdate(sql);
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    private static void insertParams(String name)
    {
        // Die Werte werden über Parameter dem SQL Befehl hinzugefügt.
        // Dies verhindert erfolgreich die Injection
        String sql = "INSERT INTO person (name) VALUES (?)";

        try (PreparedStatement statement =  DriverManager.getConnection(connectionString, "root", "").prepareStatement(sql))
        {
            statement.setString(1, name);
            System.out.println(statement);
            statement.executeUpdate();
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }

    private static void select()
    {
        String sql = "SELECT * FROM person";

        try (Statement statement =  DriverManager.getConnection(connectionString, "root", "").createStatement())
        {
            ResultSet rs = statement.executeQuery(sql);
            while(rs.next())
            {
                System.out.print(rs.getInt(1));
                System.out.println(rs.getString(2));
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
    }
}
