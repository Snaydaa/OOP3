package template.models;

import java.util.Map;

public interface HerstellerDao {
    Map<Integer,Hersteller> getAllHersteller();
    Hersteller save(String name);
    boolean updateName(int nummer, String neuerName);
    Hersteller getHerstellerById(int nummer);
}
