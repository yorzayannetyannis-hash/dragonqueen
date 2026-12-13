import com.dragonqueen.data.*;
import com.dragonqueen.progression.Progression;
import com.dragonqueen.skills.Skills;
public class SkillsCheck {
  static void check(boolean c, String m){ if(!c) throw new RuntimeException("ECHEC: "+m); System.out.println("ok  "+m); }
  static PlayerData dragon(){ PlayerData d=new PlayerData(); d.setOrigin(Origin.DRAGON); Progression.onOriginChanged(d); return d; }
  public static void main(String[] a){
    PlayerData h=new PlayerData(); h.setOrigin(Origin.HUMAN); Progression.onOriginChanged(h); h.skillPoints=50;
    check(Skills.tryBuy(h,"energy_pool")!=null && Skills.level(h,"energy_pool")==0, "Humain ne peut rien acheter");

    PlayerData d=dragon();
    d.skillPoints=0;
    check(Skills.tryBuy(d,"energy_pool")!=null, "0 point -> achat refusé");
    d.skillPoints=20;
    check(Skills.tryBuy(d,"energy_pool")==null && Skills.level(d,"energy_pool")==1 && d.skillPoints==19, "achat niv.1 coûte 1 point");
    check(Skills.tryBuy(d,"energy_pool")==null && d.skillPoints==17, "niv.2 coûte 2 points");
    check(Progression.maxEnergy(d)==100*1.2f, "énergie max +20 % avec 2 niveaux");
    check(Skills.tryBuy(d,"energy_regen")!=null, "Flux draconique exige niveau 3 du joueur");
    d.level=3; check(Skills.tryBuy(d,"energy_regen")==null, "Flux draconique OK au niveau 3 avec prérequis");
    check(Math.abs(Progression.regenPerSecond(d)-3f*1.1f)<1e-4, "régénération +10 % avec 1 niveau");
    check("Bientôt disponible".equals(Skills.tryBuy(d,"apocalypse")), "compétence sans effet réel refusée");
    check(Skills.tryBuy(d,"inconnue")!=null && Skills.tryBuy(d,null)!=null, "id inconnu / null refusé");
    d.skills.put("energy_pool",5); d.skillPoints=100;
    check(Skills.tryBuy(d,"energy_pool")!=null, "niveau maximal refusé");
    // stade requis
    PlayerData d2=dragon(); d2.skillPoints=99; d2.level=99; d2.stage=1;
    check(Skills.blockReason(1,99,99,d2.skills,Skills.get("aura"))!=null, "bientôt dispo / bloqué");
    // stade forcé par commande : niveau minimal + points donnés, l'arbre n'est plus verrouillé
    PlayerData d5=dragon(); d5.skillPoints=0; Progression.forceStage(d5,5);
    check(d5.level==70 && d5.skillPoints>=70, "evolve 5 donne niveau 70 et des points");
    check(Skills.tryBuy(d5,"blade_attack")==null, "compétence de stade 4 achetable après evolve 5");
    PlayerData d6=dragon(); int before=d6.skillPoints; Progression.setLevel(d6,10);
    check(d6.skillPoints==before+9, "level set donne les points manquants");
    // remboursement
    PlayerData d3=dragon(); d3.skillPoints=10; Skills.tryBuy(d3,"energy_pool"); Skills.tryBuy(d3,"energy_pool"); Skills.tryBuy(d3,"energy_pool");
    check(d3.skillPoints==4 && Skills.spentPoints(d3)==6, "3 niveaux = 1+2+3 = 6 points dépensés");
    d3.energy=Progression.maxEnergy(d3);
    int refund=Skills.reset(d3);
    check(refund==6 && d3.skillPoints==10 && d3.skills.isEmpty(), "réinitialisation rend les 6 points");
    check(d3.energy<=Progression.maxEnergy(d3), "énergie recalculée après reset");
    // données corrompues
    PlayerData bad=dragon(); bad.skills.put("fantome",3); bad.skills.put("energy_pool",99); bad.skills.put("roar",-2);
    Progression.sanitize(bad);
    check(!bad.skills.containsKey("fantome") && bad.skills.get("energy_pool")==5 && !bad.skills.containsKey("roar"), "sanitize: id inconnu, niveau trop haut, négatif");
    PlayerData cheat=new PlayerData(); cheat.setOrigin(Origin.HUMAN); cheat.skills.put("energy_pool",5); Progression.sanitize(cheat);
    check(cheat.skills.isEmpty(), "Humain avec compétences truquées -> effacées");
    PlayerData nul=dragon(); nul.skills=null; Progression.sanitize(nul);
    check(nul.skills!=null, "skills null -> map vide");
    check(Skills.all().size()==30, "30 compétences définies (6 branches)");
    long impl=Skills.all().stream().filter(Skills.Skill::implemented).count();
    check(impl==28, "28 compétences ont un effet réel pour l'instant");
    System.out.println("TOUS LES TESTS OK");
  }
}
