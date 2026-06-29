package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Random;

public class Mitarbeiter {
    private String mitarbeiternummer;
    private String email;
    private String vorname;
    private String nachname;
    private int einstellungsjahr;
    private int einstellungsmonat;

    // Konstruktor
    public Mitarbeiter(String mitarbeiternummer, String email, String vorname, String nachname, int einstellungsjahr, int einstellungsmonat) {
        this.mitarbeiternummer = mitarbeiternummer;
        this.email = email;
        this.vorname = vorname;
        this.nachname = nachname;
        this.einstellungsjahr = einstellungsjahr;
        this.einstellungsmonat = einstellungsmonat;
    }

    // Getter
    public String getMitarbeiternummer() { return mitarbeiternummer; }
    public String getEmail() { return email; }
    public String getVorname() { return vorname; }
    public String getNachname() { return nachname; }

    /**
     * METHODE 1: Erzeugt eine einstellige Prüfzahl (0-9) aus den ASCII-Werten der E-Mail.
     */
    private static int calculateEmailPruefzahl(String email) {
        if (email == null || email.isEmpty()) return 0;

        int[] asciiWerte = new int[email.length()];
        for (int i = 0; i < email.length(); i++) {
            asciiWerte[i] = (int) email.charAt(i); // Holt den ASCII-Wert des Zeichens
        }

        int summe = 0;
        for (int wert : asciiWerte) {
            summe += wert;
        }
        return summe % 10;
    }

    /**
     * METHODE 2: Verschlüsselt den PIN-String in ein unlesbares Byte-Array via int-Array.
     */
    private static byte[] hashPin(String pin) {
        if (pin == null) return new byte[0];

        int[] ziffern = new int[pin.length()];
        for (int i = 0; i < pin.length(); i++) {
            ziffern[i] = Character.getNumericValue(pin.charAt(i));
        }

        byte[] hash = new byte[ziffern.length];
        for (int i = 0; i < ziffern.length; i++) {
            hash[i] = (byte) ((ziffern[i] * 13 + 27) % 128); // Mathematische Transformation
        }
        return hash;
    }

    /**
     * METHODE 3: Generiert einen 6-stelligen PIN (5 Stellen Random + 1 Stelle E-Mail-Prüfzahl).
     */
    private static String generate6DigitPin(String email) {
        Random rand = new Random();
        int randomFuenfsteller = 10000 + rand.nextInt(90000); // Garantiert 5 Stellen
        int pruefzahl = calculateEmailPruefzahl(email);
        return String.valueOf(randomFuenfsteller) + pruefzahl; // 6-stelliger String
    }

    /**
     * REGISTRIERUNG: Erstellt den Mitarbeiter und gibt den Klartext-PIN an das Hauptprogramm zurück.
     */
    public static String registerEmployee(String vorname, String nachname, String email, int jahr, int monat) {
        // Kürzel aus Namen extrahieren (jeweils die ersten 2 Buchstaben)
        String vonVorname = vorname.substring(0, Math.min(2, vorname.length())).toUpperCase();
        String vonNachname = nachname.substring(0, Math.min(2, nachname.length())).toUpperCase();

        // Format: MA-ERMU-2026-6
        String mitarbeiterNummer = "MA-" + vonVorname + vonNachname + "-" + jahr + "-" + monat;

        // PIN generieren und für die DB hashen
        String klartextPin = generate6DigitPin(email);
        byte[] pinHash = hashPin(klartextPin);

        System.out.println("[System] Registriere Mitarbeiter...");
        System.out.println(">> Nummer: " + mitarbeiterNummer);
        System.out.println(">> E-Mail: " + email);
        System.out.println(">> Generierter PIN im Terminal: " + klartextPin);

        String sql = "INSERT INTO mitarbeiter (mitarbeiternummer, email, pin_hash, vorname, nachname, einstellungsjahr, einstellungsmonat) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = MySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, mitarbeiterNummer);
            stmt.setString(2, email);
            stmt.setBytes(3, pinHash); // setBytes() für VARBINARY-Spalte
            stmt.setString(4, vorname);
            stmt.setString(5, nachname);
            stmt.setInt(6, jahr);
            stmt.setInt(7, monat);

            if (stmt.executeUpdate() > 0) {
                return klartextPin; // Rückgabe des Klartext-PINs an die Main
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // Fehlgeschlagen
    }

    /**
     * VERIFIZIERUNG: Der zweistufige Login-Check (Vor-Check + Datenbank-Hashvergleich).
     */
    public static Mitarbeiter verifyLogin(String email, String eingegebenerPin) {
        if (email == null || eingegebenerPin == null || eingegebenerPin.length() < 2) return null;

        // --- SCHRITT 1: Mathematischer Vor-Check (Ohne DB-Last) ---
        char letzteZifferChar = eingegebenerPin.charAt(eingegebenerPin.length() - 1);
        int extrahiertePruefzahl = Character.getNumericValue(letzteZifferChar);

        int erwartetePruefzahl = calculateEmailPruefzahl(email);

        if (extrahiertePruefzahl != erwartetePruefzahl) {
            System.err.println("Login abgelehnt (Vor-Check FAILED): " + extrahiertePruefzahl + " passt nicht zu " + erwartetePruefzahl);
            return null; // Sofortiger Abbruch
        }

        System.out.println("Vor-Check erfolgreich! Prüfzahl stimmt überein. Starte DB-Abgleich...");

        // --- SCHRITT 2: Datenbank-Check mit Hash-Vergleich ---
        String sql = "SELECT * FROM mitarbeiter WHERE email = ?";
        try (Connection conn = MySQL.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    byte[] gespeicherterHash = rs.getBytes("pin_hash");
                    byte[] eingabeHash = hashPin(eingegebenerPin);

                    // Byte-Arrays vergleichen
                    if (Arrays.equals(gespeicherterHash, eingabeHash)) {
                        return new Mitarbeiter(
                                rs.getString("mitarbeiternummer"), email,
                                rs.getString("vorname"), rs.getString("nachname"),
                                rs.getInt("einstellungsjahr"), rs.getInt("einstellungsmonat")
                        );
                    } else {
                        System.out.println("Login abgelehnt: PIN-Hash stimmt nicht überein!");
                    }
                } else {
                    System.out.println("Login abgelehnt: E-Mail existiert nicht.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}