import com.telelogic.rhapsody.core.*;

public class ReplaceStateAttributes {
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

    String[] blocks = {"VITFEU", "Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};

    // 1) Remove all existing attributes on these blocks
    for (String bName : blocks) {
      IRPClass block = (IRPClass) pkg.findNestedElement(bName, "Class");
      if (block == null) continue;
      IRPCollection attrs = block.getAttributes();
      // collect first because deleting while iterating can be unsafe
      java.util.List<IRPAttribute> toDelete = new java.util.ArrayList<IRPAttribute>();
      for (int i = 1; i <= attrs.getCount(); i++) {
        toDelete.add((IRPAttribute) attrs.getItem(i));
      }
      for (IRPAttribute a : toDelete) {
        System.out.println("Delete " + bName + "." + a.getName());
        a.deleteFromProject();
      }
    }

    IRPClassifier intType = (IRPClassifier) project.findNestedElementRecursive("int", "Type");
    IRPClassifier floatType = (IRPClassifier) project.findNestedElementRecursive("float", "Type");
    IRPClassifier boolType = (IRPClassifier) project.findNestedElementRecursive("bool", "Type");

    // 2) Add only state-related attributes
    // Reservoir: water quantity currently in tank
    add(pkg, "Reservoir", "quantiteEau", floatType, "0");
    // Detection: whether a heat/fire source is currently detected
    add(pkg, "Detection", "detecte", boolType, "false");
    // Carburant: fuel quantity currently available (same idea as water)
    add(pkg, "Carburant", "quantiteCarburant", floatType, "0");

    // Chassis, CanonsEau, Comms, VITFEU intentionally left without attributes

    project.save();
    System.out.println("DONE");
  }

  static void add(IRPPackage pkg, String blockName, String attrName, IRPClassifier type, String def) {
    IRPClass block = (IRPClass) pkg.findNestedElement(blockName, "Class");
    IRPAttribute attr = block.addAttribute(attrName);
    if (type != null) attr.setType(type);
    try { attr.setDefaultValue(def); } catch (Exception e) {
      try { attr.addStringDefaultValue(def); } catch (Exception ignored) {}
    }
    System.out.println("Add " + blockName + "." + attrName + " : " + (type != null ? type.getName() : "?") + " = " + def);
  }
}