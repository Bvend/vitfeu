import com.telelogic.rhapsody.core.*;
import java.util.*;

public class CreateInternalBdd {
  public static void main(String[] args) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    if (app == null) throw new IllegalStateException("Open Rhapsody first");
    IRPProject project = app.activeProject();
    if (project == null) throw new IllegalStateException("No active project");

    IRPPackage pkg = null;
    IRPCollection packages = project.getPackages();
    for (int i = 1; i <= packages.getCount(); i++) {
      IRPPackage p = (IRPPackage) packages.getItem(i);
      if ("VITFEU_Model".equals(p.getName())) pkg = p;
    }
    if (pkg == null) throw new IllegalStateException("VITFEU_Model not found");

    String diagName = "BDD_VITFEU_Interne";
    IRPModelElement old = pkg.findNestedElement(diagName, "ObjectModelDiagram");
    if (old != null) {
      old.deleteFromProject();
      System.out.println("Removed previous " + diagName);
    }

    IRPDiagram bdd = (IRPDiagram) pkg.addNewAggr("Block Definition Diagram", diagName);

    String[] names = {"VITFEU", "Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};
    List<IRPModelElement> elems = new ArrayList<>();
    Map<String, IRPClass> blocks = new LinkedHashMap<>();
    for (String n : names) {
      IRPClass c = (IRPClass) pkg.findNestedElement(n, "Class");
      if (c == null) throw new IllegalStateException("Missing block: " + n);
      blocks.put(n, c);
      elems.add(c);
    }

    // Ensure compositions exist (idempotent)
    IRPClass vitfeu = blocks.get("VITFEU");
    for (String part : new String[]{"Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"}) {
      try {
        vitfeu.addRelationTo(blocks.get(part), "its" + part, "Composition", "1", "theVITFEU", "Association", "1", "");
        System.out.println("Composition OK: VITFEU -> " + part);
      } catch (Exception e) {
        System.out.println("Composition already present for " + part);
      }
    }

    // Layout: VITFEU on top center, parts in a row below
    bdd.addNewNodeForElement(vitfeu, 320, 40, 180, 100);
    System.out.println("Placed VITFEU");

    String[] parts = {"Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};
    int startX = 40, y = 220, w = 140, h = 90, gap = 30;
    for (int i = 0; i < parts.length; i++) {
      int x = startX + i * (w + gap);
      bdd.addNewNodeForElement(blocks.get(parts[i]), x, y, w, h);
      System.out.println("Placed " + parts[i]);
    }

    // Show composition/association links
    try {
      IRPCollection col = app.createNewCollection();
      for (IRPModelElement el : elems) col.addItem(el);
      IRPCollection relTypes = app.createNewCollection();
      relTypes.setSize(2);
      relTypes.setString(1, "Association");
      relTypes.setString(2, "Composition");
      bdd.populateDiagram(col, relTypes, "fromto");
    } catch (Exception e) {
      System.out.println("populateDiagram: " + e.getMessage());
    }

    // Dedupe nodes if populate re-added them
    IRPCollection ges = bdd.getGraphicalElements();
    IRPCollection removeCol = app.createNewCollection();
    Map<String, Boolean> seen = new LinkedHashMap<>();
    for (int i = 1; i <= ges.getCount(); i++) {
      IRPGraphElement ge = (IRPGraphElement) ges.getItem(i);
      if (!(ge instanceof IRPGraphNode)) continue;
      IRPGraphNode node = (IRPGraphNode) ge;
      IRPModelElement mo = node.getModelObject();
      if (mo == null) continue;
      String key = mo.getMetaClass() + "::" + mo.getName();
      if (seen.containsKey(key)) removeCol.addGraphicalItem(ge);
      else seen.put(key, Boolean.TRUE);
    }
    if (removeCol.getCount() > 0) {
      bdd.removeGraphElements(removeCol);
      System.out.println("Removed duplicate nodes: " + removeCol.getCount());
    }

    System.out.println("Final graphical elements = " + bdd.getGraphicalElements().getCount());
    project.save();
    System.out.println("DONE: open " + diagName);
  }
}