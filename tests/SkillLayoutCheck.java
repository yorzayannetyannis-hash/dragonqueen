import com.dragonqueen.skills.*;
import java.util.*;
public class SkillLayoutCheck {
  static void check(boolean c, String m){ if(!c) throw new RuntimeException("ECHEC: "+m); System.out.println("ok  "+m); }
  public static void main(String[] a){
    List<Skills.Skill> all = Skills.all();
    check(all.stream().allMatch(s -> SkillLayout.pos(s.id())!=null), "chaque compétence a une position");
    double min=1e9; String who="";
    for (int i=0;i<all.size();i++) for (int j=i+1;j<all.size();j++){
      SkillLayout.Pos p=SkillLayout.pos(all.get(i).id()), q=SkillLayout.pos(all.get(j).id());
      double d=Math.hypot(p.x()-q.x(),p.y()-q.y());
      if(d<min){min=d;who=all.get(i).id()+"/"+all.get(j).id();}
    }
    System.out.println("    distance minimale entre 2 noeuds : "+Math.round(min)+" ("+who+")");
    check(min>=40, "aucun chevauchement (distance min >= 40)");
    for (Skills.Skill s : all) if (s.prereq()!=null) check(Skills.get(s.prereq())!=null && Skills.get(s.prereq()).branch()==s.branch(), "prérequis de "+s.id()+" existe, même branche");
    for (Skills.Branch b : Skills.Branch.values()) check(Skills.inBranch(b).stream().anyMatch(s->s.prereq()==null), "branche "+b+" a un noeud de départ");
    EnumSet<SkillLayout.Rarity> seen=EnumSet.noneOf(SkillLayout.Rarity.class);
    for (Skills.Skill s: all) seen.add(SkillLayout.rarity(s));
    check(seen.size()==6, "les 6 raretés sont présentes : "+seen);
    double maxR=0; for (Skills.Skill s: all){SkillLayout.Pos p=SkillLayout.pos(s.id()); maxR=Math.max(maxR,Math.hypot(p.x(),p.y()));}
    System.out.println("    rayon max du réseau : "+Math.round(maxR));
    System.out.println("TOUS LES TESTS OK");
  }
}
