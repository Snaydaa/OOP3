package template.models;

import java.util.Map;

public class HerstellerService {
    private static final HerstellerDao herstellerDao = new HerstellerDaoImpl();

    public static void selectHersteller() {
        // 1. Die fertige Map aus dem DAO holen
        Map<Integer, Hersteller> geladeneHersteller = herstellerDao.getAllHersteller();

        // 2. Alle Einträge auf einmal in die statische Map im Speicher übertragen
        Hersteller.hersteller.putAll(geladeneHersteller);
    }

    public static Hersteller createHersteller(String name) {
        // Über das DAO in DB speichern
        Hersteller neuerHersteller = herstellerDao.save(name);

        // Wenn erfolgreich, auch im Cache registrieren
        if (neuerHersteller != null) {
            Hersteller.hersteller.put(neuerHersteller.getNummer(), neuerHersteller);
        }
        return neuerHersteller;
    }

    public static boolean updateHersteller(Hersteller hersteller, String attribut, Object wert) {
        // Da wir nur "name" ändern können, prüfen wir das Attribut ab
        if ("name".equalsIgnoreCase(attribut) && wert instanceof String) {
            String neuerName = (String) wert;

            // 1. In der Datenbank aktualisieren via DAO
            boolean erfolg = herstellerDao.updateName(hersteller.getNummer(), neuerName);

            if (erfolg) {
                // 2. Daten im Speicher neu laden, um die Map zu aktualisieren
                selectHersteller();
                return true;
            }
        }
        return false;
    }

    public static Hersteller findHersteller(int nummer) {
        // 1. Prüfen, ob wir den Hersteller bereits im Speicher (Map) haben
        if (Hersteller.hersteller.containsKey(nummer)) {
            System.out.println("[Service] Hersteller " + nummer + " im Speicher gefunden.");
            return Hersteller.hersteller.get(nummer);
        }

        // 2. Wenn nicht im Speicher, via DAO direkt aus der DB laden
        System.out.println("[Service] Hersteller " + nummer + " nicht im Speicher. Frage Datenbank an...");
        Hersteller hersteller = herstellerDao.getHerstellerById(nummer);

        // 3. Wenn in der DB gefunden, im Speicher für die Zukunft cachen
        if (hersteller != null) {
            Hersteller.hersteller.put(hersteller.getNummer(), hersteller);
        }

        return hersteller;
    }
}
