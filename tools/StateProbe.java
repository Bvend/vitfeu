import com.telelogic.rhapsody.core.*;

public class StateProbe {
  public static void main(String[] a) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject p = app.activeProject();
    IRPPackage pkg = null;
    IRPCollection pkgs = p.getPackages();
    for (int i = 1; i <= pkgs.getCount(); i++) {
      IRPPackage x = (IRPPackage) pkgs.getItem(i);
      if ("VITFEU_Model".equals(x.getName())) {
        pkg = x;
      }
    }
    IRPClass vit = (IRPClass) pkg.findNestedElement("VITFEU", "Class");
    IRPStatechart sc = vit.addStatechart();
    try {
      sc.setName("ProbeSTM");
    } catch (Exception e) {
    }
    System.out.println("sc=" + sc.getName() + " meta=" + sc.getMetaClass());
    IRPState root = sc.getRootState();
    System.out.println("root=" + root.getName() + " meta=" + root.getMetaClass() + " ud=" + root.getUserDefinedMetaClass());

    try {
      IRPModelElement s1 = sc.addNewAggr("State", "S_OnChart");
      System.out.println("chart.addNewAggr State OK " + s1.getName() + " owner=" + s1.getOwner().getName());
    } catch (Exception e) {
      System.out.println("chart.addNewAggr State FAIL " + e.getMessage());
    }

    try {
      IRPModelElement s3 = root.addNewAggr("State", "S_RootAggr");
      System.out.println("root.addNewAggr OK " + s3.getName());
    } catch (Exception e) {
      System.out.println("root.addNewAggr FAIL " + e.getMessage());
    }

    IRPFlowchart fc = pkg.addActivityDiagram();
    try {
      fc.setName("ProbeACT");
    } catch (Exception e) {
    }
    IRPState fr = fc.getRootState();
    System.out.println("fc root=" + fr.getName() + " meta=" + fr.getMetaClass());
    try {
      IRPModelElement a1 = fc.addNewAggr("State", "A_OnFc");
      System.out.println("fc.addNewAggr State OK " + a1.getName());
    } catch (Exception e) {
      System.out.println("fc.addNewAggr State FAIL " + e.getMessage());
    }
    try {
      IRPModelElement a2 = fc.addNewAggr("Action", "A_Action");
      System.out.println("fc.addNewAggr Action OK " + a2.getName() + " meta=" + a2.getMetaClass());
    } catch (Exception e) {
      System.out.println("fc.addNewAggr Action FAIL " + e.getMessage());
    }
    IRPActivityDiagram ad = fc.getFlowchartDiagram();
    String[] types = {"State", "Action", "ActionBlock", "CallBehaviorAction", "OpaqueAction", "ActivityFinal"};
    for (String t : types) {
      try {
        IRPGraphNode n = ad.addNewNodeByType(t, 100, 100, 120, 60);
        System.out.println("node " + t + " OK model=" + n.getModelObject().getName() + " meta=" + n.getModelObject().getMetaClass());
      } catch (Exception e) {
        System.out.println("node " + t + " FAIL " + e.getMessage());
      }
    }

    IRPSequenceDiagram sd = (IRPSequenceDiagram) pkg.findNestedElement("SEQ_Intervention_Feu_Foret", "SequenceDiagram");
    if (sd != null) {
      IRPCollection ge = sd.getGraphicalElements();
      System.out.println("SEQ graphical count=" + ge.getCount());
      for (int i = 1; i <= ge.getCount(); i++) {
        IRPGraphElement g = (IRPGraphElement) ge.getItem(i);
        System.out.println("  ge " + i + " " + g.getClass().getSimpleName() + " model=" + (g.getModelObject() != null ? g.getModelObject().getName() : "null"));
      }
      String[] msgTypes = {"Message", "Message_Message", "SysMLMessage", "Arrow", "Line"};
      if (ge.getCount() >= 2) {
        IRPGraphNode n1 = (IRPGraphNode) ge.getItem(1);
        IRPGraphNode n2 = (IRPGraphNode) ge.getItem(2);
        for (String t : msgTypes) {
          try {
            IRPGraphEdge edge = sd.addNewEdgeByType(t, n1, 20, 120, n2, 20, 120);
            System.out.println("edge " + t + " OK");
          } catch (Exception e) {
            System.out.println("edge " + t + " FAIL " + e.getMessage());
          }
        }
      }
    }
  }
}
