import com.dragonqueen.data.*;
import com.dragonqueen.progression.Progression;
public class ProgressionCheck {
  static void check(boolean c, String m){ if(!c) throw new RuntimeException("ECHEC: "+m); System.out.println("ok  "+m); }
  public static void main(String[] a){
    PlayerData h = new PlayerData(); h.setOrigin(Origin.HUMAN); Progression.onOriginChanged(h);
    check(Progression.addXp(h,100000).levelsGained()==0 && h.stage==0, "Humain ne progresse pas");
    check(!Progression.forceStage(h,5), "Humain ne peut pas etre stade 5");
    check(Progression.maxEnergy(h.stage)==0 && !Progression.regen(h,5), "Humain: pas d'energie");
    PlayerData d = new PlayerData(); d.setOrigin(Origin.DRAGON); Progression.onOriginChanged(d);
    check(d.stage==1 && d.level==1 && d.energy==100, "Dragon demarre stade 1, energie max");
    check(d.skillPoints==Progression.STARTER_SKILL_POINTS, "un nouveau Dragon recoit les points de depart");
    Progression.addXp(d, 100);
    check(d.level==2 && d.skillPoints==Progression.STARTER_SKILL_POINTS+1, "100 xp -> niveau 2, +1 point");
    for(int i=0;i<200;i++) Progression.addXp(d, 1_000_000);
    check(d.level==Progression.MAX_LEVEL && d.stage==5, "xp massive -> niveau max et stade 5");
    check(d.xp==0, "xp remise a 0 au niveau max");
    Progression.setLevel(d, 1); d.stage=1;
    check(Progression.forceStage(d,3) && d.stage==3, "evolve admin ignore conditions");
    d.energy=0; Progression.regen(d,10);
    check(d.energy==Progression.regenPerSecond(3)*10, "regeneration");
    d.energy=99999; Progression.clampEnergy(d);
    check(d.energy==Progression.maxEnergy(3), "energie plafonnee");
    check(Progression.tryConsumeEnergy(d,10) && !Progression.tryConsumeEnergy(d,99999), "consommation d'energie");
    PlayerData bad = new PlayerData(); bad.setOrigin(Origin.DRAGON); bad.stage=99; bad.level=-4; bad.xp=-5; bad.energy=Float.NaN; bad.skillPoints=-3;
    Progression.sanitize(bad);
    check(bad.stage==5 && bad.level==1 && bad.xp==0 && bad.energy==0 && bad.skillPoints==0, "donnees corrompues assainies");
    PlayerData hb = new PlayerData(); hb.setOrigin(Origin.HUMAN); hb.stage=5; hb.level=50; hb.skillPoints=9;
    Progression.sanitize(hb);
    check(hb.stage==0 && hb.skillPoints==0, "Humain triche (stade 5 dans le fichier) remis a zero");
    System.out.println("TOUS LES TESTS OK");
  }
}
