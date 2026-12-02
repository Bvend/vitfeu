import com.telelogic.rhapsody.core.*;
public class CleanupActs {
  public static void main(String[] a) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject p = app.activeProject();
    IRPCollection all = p.getNestedElementsRecursive();
    IRPFlowchart keep = null;
    for (int i = 1; i <= all.getCount(); i++) {
      IRPModelElement e = (IRPModelElement) all.getItem(i);
      if (!"ActivityDiagram".equals(e.getMetaClass()) && !"Flowchart".equals(e.getMetaClass())) continue;
      // In this model ActivityDiagram meta appears for flowcharts
      System.out.println("Found activity-like: " + e.getMetaClass() + " name=" + e.getName() + " owner=" + e.getOwner().getName());
    }
    // Find the one that owns Alerte_COAF
    for (int i = 1; i <= all.getCount(); i++) {
      IRPModelElement e = (IRPModelElement) all.getItem(i);
      if ("Alerte_COAF".equals(e.getName()) && "State".equals(e.getMetaClass())) {
        IRPModelElement owner = e.getOwner();
        System.out.println("Actions owner chart=" + owner.getName() + " meta=" + owner.getMetaClass());
        keep = (IRPFlowchart) owner;
      }
    }
    if (keep != null) {
      try { keep.setName("ACT_Intervention_Feu_Foret"); System.out.println("Renamed keep to ACT_Intervention_Feu_Foret"); } catch(Exception ex){ System.out.println("rename: "+ex.getMessage()); }
    }
    // Delete empty / probe charts
    String[] del = {"activity_0","activity_2","ProbeACT","activity_4"};
    // careful: if keep is activity_4, rename first then don't delete it by old name - find by identity
    all = p.getNestedElementsRecursive();
    for (int i = all.getCount(); i >= 1; i--) {
      IRPModelElement e = (IRPModelElement) all.getItem(i);
      if (!"ActivityDiagram".equals(e.getMetaClass())) continue;
      if (keep != null && e.getName().equals(keep.getName()) && e.getOwner().getName().equals(keep.getOwner().getName())) {
        continue;
      }
      // delete charts without Alerte_COAF child
      boolean hasSteps = false;
      try {
        IRPModelElement child = e.findNestedElement("Alerte_COAF", "State");
        hasSteps = child != null;
      } catch(Exception ignored) {}
      if (!hasSteps) {
        System.out.println("Deleting empty/probe activity: " + e.getName());
        try { e.deleteFromProject(); } catch(Exception ex){ System.out.println("del fail "+ex.getMessage()); }
      }
    }
    // Also delete duplicate ACT if empty
    all = p.getNestedElementsRecursive();
    for (int i = all.getCount(); i >= 1; i--) {
      IRPModelElement e = (IRPModelElement) all.getItem(i);
      if (!"ActivityDiagram".equals(e.getMetaClass())) continue;
      if (!"ACT_Intervention_Feu_Foret".equals(e.getName())) continue;
      boolean hasSteps = e.findNestedElement("Alerte_COAF", "State") != null;
      if (!hasSteps) {
        System.out.println("Deleting empty ACT named diagram");
        e.deleteFromProject();
      } else {
        System.out.println("Keeping ACT_Intervention_Feu_Foret with steps");
      }
    }
    p.save();
    System.out.println("cleanup saved");
  }
}