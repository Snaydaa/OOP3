package template.models;

import template.MySQL;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class HerstellerDaoImpl implements HerstellerDao {
    @Override
    public Map<Integer, Hersteller> getAllHersteller() {
        // Map statt Liste instanziieren
        Map<Integer, Hersteller> map = new HashMap<>();
        String sql = "SELECT * FROM hersteller";

        try (Connection connection = MySQL.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            while (rs.next()) {
                int nummer = rs.getInt("nummer");
                String name = rs.getString("name");

                // Objekt erstellen und mit der 'nummer' als Key in die Map legen
                map.put(nummer, new Hersteller(nummer, name));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    @Override
    public Hersteller save(String name) {
        String sql = "INSERT INTO hersteller (name) VALUES (?)";

        try (Connection connection = MySQL.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    int nummer = rs.getInt(1);
                    return new Hersteller(nummer, name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean updateName(int nummer, String neuerName) {
        // Sicherer als dynamische Stringverkettung: Feste SQL-Struktur nutzen
        String sql = "UPDATE hersteller SET name = ? WHERE nummer = ?";

        try (Connection connection = MySQL.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, neuerName);
            statement.setInt(2, nummer);

            int anzahl = statement.executeUpdate();
            return anzahl == 1;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Hersteller getHerstellerById(int nummer) {
        String sql = "SELECT * FROM hersteller WHERE nummer = ?";

        try (Connection connection = MySQL.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, nummer);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    // Erstellt und gibt das gefundene Objekt zurück
                    return new Hersteller(nummer, name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Gibt null zurück, wenn die ID nicht existiert
    }
}
