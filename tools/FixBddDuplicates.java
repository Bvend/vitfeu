import com.telelogic.rhapsody.core.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FixBddDuplicates {
  public static void main(String[] args) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    if (app == null) {
      throw new IllegalStateException("Open Rhapsody first");
    }
    IRPProject project = app.activeProject();
    if (project == null) {
      throw new IllegalStateException("No active project");
    }

    IRPPackage pkg = null;
    IRPCollection packages = project.getPackages();
    for (int i = 1; i <= packages.getCount(); i++) {
      IRPPackage p = (IRPPackage) packages.getItem(i);
      if ("VITFEU_Model".equals(p.getName())) {
        pkg = p;
      }
    }
    if (pkg == null) {
      throw new IllegalStateException("VITFEU_Model not found");
    }

    // Delete old BDD and recreate clean (avoids leftover duplicate graphics)
    IRPModelElement old = pkg.findNestedElement("BDD_VITFEU_Contexte", "ObjectModelDiagram");
    if (old != null) {
      System.out.println("Deleting old BDD with duplicates...");
      old.deleteFromProject();
    }

    IRPDiagram bdd = (IRPDiagram) pkg.addNewAggr("Block Definition Diagram", "BDD_VITFEU_Contexte");

    String[] blockNames = {"VITFEU", "Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};
    String[] actorNames = {"COAF", "EAUDAIR", "Operateur", "Hydrant", "Autre_VITFEU"};
    List<IRPModelElement> elems = new ArrayList<>();
    for (String n : blockNames) {
      IRPModelElement el = pkg.findNestedElement(n, "Class");
      if (el != null) {
        elems.add(el);
      }
    }
    for (String n : actorNames) {
      IRPModelElement el = pkg.findNestedElement(n, "Actor");
      if (el != null) {
        elems.add(el);
      }
    }

    int perRow = 4;
    int w = 160, h = 90, gapX = 40, gapY = 40, startX = 40, startY = 40;
    for (int i = 0; i < elems.size(); i++) {
      IRPModelElement el = elems.get(i);
      int row = i / perRow;
      int col = i % perRow;
      int x = startX + col * (w + gapX);
      int y = startY + row * (h + gapY);
      bdd.addNewNodeForElement(el, x, y, w, h);
      System.out.println("Placed once: " + el.getName());
    }

    // Draw existing relations once (compositions/associations)
    try {
      IRPCollection col = app.createNewCollection();
      for (IRPModelElement el : elems) {
        col.addItem(el);
      }
      IRPCollection relTypes = app.createNewCollection();
      relTypes.setSize(1);
      relTypes.setString(1, "Association");
      bdd.populateDiagram(col, relTypes, "fromto");
    } catch (Exception e) {
      System.out.println("populateDiagram: " + e.getMessage());
    }

    // Dedupe nodes if populate added extras
    IRPCollection ges = bdd.getGraphicalElements();
    Map<String, IRPGraphNode> first = new LinkedHashMap<>();
    IRPCollection dupes = app.createNewCollection();
    for (int i = 1; i <= ges.getCount(); i++) {
      IRPGraphElement ge = (IRPGraphElement) ges.getItem(i);
      if (!(ge instanceof IRPGraphNode)) {
        continue;
      }
      IRPGraphNode node = (IRPGraphNode) ge;
      IRPModelElement mo = node.getModelObject();
      if (mo == null) {
        continue;
      }
      String key = mo.getMetaClass() + "::" + mo.getName();
      if (first.containsKey(key)) {
        dupes.addItem(mo); // wrong - need graph element
      } else {
        first.put(key, node);
      }
    }

    // Rebuild dupe collection properly with graph elements
    IRPCollection removeCol = app.createNewCollection();
    Map<String, Boolean> seen = new LinkedHashMap<>();
    for (int i = 1; i <= ges.getCount(); i++) {
      IRPGraphElement ge = (IRPGraphElement) ges.getItem(i);
      if (!(ge instanceof IRPGraphNode)) {
        continue;
      }
      IRPGraphNode node = (IRPGraphNode) ge;
      IRPModelElement mo = node.getModelObject();
      if (mo == null) {
        continue;
      }
      String key = mo.getMetaClass() + "::" + mo.getName();
      if (seen.containsKey(key)) {
        removeCol.addGraphicalItem(ge);
      } else {
        seen.put(key, Boolean.TRUE);
      }
    }
    if (removeCol.getCount() > 0) {
      bdd.removeGraphElements(removeCol);
      System.out.println("Removed duplicate nodes: " + removeCol.getCount());
    }

    System.out.println("Final graphical elements = " + bdd.getGraphicalElements().getCount());
    System.out.println("Unique blocks/actors = " + elems.size());
    project.save();
    System.out.println("DONE - reopen BDD_VITFEU_Contexte");
  }
}
