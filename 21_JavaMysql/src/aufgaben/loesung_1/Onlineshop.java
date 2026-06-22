package aufgaben_insert_update.loesung_1;



import aufgaben_insert_update.loesung_1.models.*;
import aufgaben_insert_update.loesung_1.models.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Onlineshop
{
    public static void main(String[] args)
    {
        // Reihenfolge beachten: Wir müssen zuerst Hersteller laden,
        // damit wir für die Artikel auch die Hersteller-Referenzen speichern können
        HerstellerService.selectHersteller();
        ArtikelService.selectArtikel();

        for (Hersteller h : Hersteller.hersteller.values())
            System.out.println(h); // toString() wird automatisch durch println aufgerufen
        for (Artikel a : Artikel.artikel.values())
            System.out.println(a);

        KundeService.selectKunde();
        AdresseService.selectAdresse();
        BestellungService.selectBestellung();
        BestellpositionService.selectBestellposition();

        for (Bestellposition b : Bestellposition.bestellpositionen)
            System.out.println(b);

        Artikel artikel = ArtikelService.createArtikel("BluRay Player Deluxe", BigDecimal.valueOf(129.90), Hersteller.hersteller.get(1));
        artikel.setPreis(BigDecimal.valueOf(29.99));
        Kunde k = KundeService.createKunde("Cirillo");
        Adresse l = AdresseService.createAdresse("Schöne Straße 1", "12345", "Hauptstadt", k);
        Bestellung b = BestellungService.createBestellung(LocalDateTime.now(), k, l, l);
        Bestellposition bestellposition = BestellpositionService.createBestellposition(b, artikel, 1);
        bestellposition.setAnzahl(2);

        for (Bestellposition bp : Bestellposition.bestellpositionen)
            System.out.println(bp);

        Hersteller neuerHersteller = HerstellerService.createHersteller("Ein super toller neuer Hersteller für nette Dinge");
        // Zu Assertions: https://dbs.cs.uni-duesseldorf.de/lehre/docs/java/javabuch/html/k100044.html
        assert neuerHersteller != null;
        neuerHersteller.setName("Dieser Hersteller hat nun einen neuen Namen");

        for (Hersteller h : Hersteller.hersteller.values())
            System.out.println(h);

        Artikel neuerArtikel = ArtikelService.createArtikel("BluRay Player Deluxe", BigDecimal.valueOf(129.90), neuerHersteller);

        if (neuerArtikel != null)
            neuerArtikel.setPreis(BigDecimal.valueOf(29.99));

        for (Artikel a : Artikel.artikel.values())
            System.out.println(a);
    }
}
