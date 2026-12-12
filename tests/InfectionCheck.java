import com.dragonqueen.data.Origin;
import com.dragonqueen.data.PlayerData;
import com.dragonqueen.progression.Progression;

public class InfectionCheck {
    static int fails = 0;
    static void check(String n, boolean ok) { System.out.println((ok ? "PASS " : "FAIL ") + n); if (!ok) fails++; }
    public static void main(String[] a) {
        PlayerData h = new PlayerData(); h.setOrigin(Origin.HUMAN); Progression.onOriginChanged(h);
        check("humain sain s'infecte", Progression.infect(h) && h.infection == 1);
        check("double infection refusee", !Progression.infect(h));
        PlayerData dr = new PlayerData(); dr.setOrigin(Origin.DRAGON); Progression.onOriginChanged(dr);
        check("dragon non infectable", !Progression.infect(dr) && dr.infection == 0);
        check("pas de xp avant seuil", !Progression.addInfectionXp(h, 50) && h.infection == 1);
        check("stade 2 a 100", Progression.addInfectionXp(h, 50) && h.infection == 2);
        Progression.addInfectionXp(h, 100000);
        check("plafond stade 4", h.infection == 4);
        h.infection = 9; Progression.sanitize(h);
        check("sanitize clamp 4", h.infection == 4);
        h.setOrigin(Origin.DRAGON); Progression.sanitize(h);
        check("dragon perd infection", h.infection == 0);
        PlayerData n = new PlayerData(); n.infection = 3; Progression.sanitize(n);
        check("sans origine pas infecte", n.infection == 0);
        PlayerData h2 = new PlayerData(); h2.setOrigin(Origin.HUMAN); Progression.onOriginChanged(h2);
        check("stage force", Progression.setInfectionStage(h2, 3) && h2.infection == 3 && h2.infectionXp == 300);
        check("remove", Progression.removeInfection(h2) && h2.infection == 0 && !Progression.removeInfection(h2));
        System.exit(fails);
    }
}
