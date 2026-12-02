import com.telelogic.rhapsody.core.*;
public class RenameAct {
  public static void main(String[] a) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject p = app.activeProject();
    IRPCollection all = p.getNestedElementsRecursive();
    for (int i=1;i<=all.getCount();i++) {
      IRPModelElement e=(IRPModelElement)all.getItem(i);
      if ("activity_4".equals(e.getName()) && "ActivityDiagram".equals(e.getMetaClass())) {
        try { e.setDisplayName("ACT_Intervention_Feu_Foret"); System.out.println("displayName set"); } catch(Exception ex){ System.out.println("display fail "+ex.getMessage()); }
        try { e.setDescription("Activity Diagram - Intervention feu de foret"); System.out.println("desc set"); } catch(Exception ex){}
        p.save();
        System.out.println("done name="+e.getName()+" display="+e.getDisplayName());
      }
    }
  }
}