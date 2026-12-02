import com.telelogic.rhapsody.core.*;

public class AddBlockAttributes {
  static IRPApplication app;
  static IRPPackage pkg;

  public static void main(String[] args) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    app = RhapsodyAppServer.getActiveRhapsodyApplication();
    if (app == null) throw new IllegalStateException("Open Rhapsody first");
    IRPProject project = app.activeProject();
    if (project == null) throw new IllegalStateException("No active project");

    IRPCollection packages = project.getPackages();
    for (int i = 1; i <= packages.getCount(); i++) {
      IRPPackage p = (IRPPackage) packages.getItem(i);
      if ("VITFEU_Model".equals(p.getName())) pkg = p;
    }
    if (pkg == null) throw new IllegalStateException("VITFEU_Model not found");

    // VITFEU system-level attrs
    addAttr("VITFEU", "autonomieHeures", "int", "6");
    addAttr("VITFEU", "rayonActionKm", "int", "100");
    addAttr("VITFEU", "nombreOperateursMin", "int", "4");
    addAttr("VITFEU", "tempsInstallationMin", "int", "15");
    addAttr("VITFEU", "tempsDesinstallationMin", "int", "15");

    // Chassis
    addAttr("Chassis", "baseRoulanteMarche", "boolean", "true");
    addAttr("Chassis", "mobiliteEauCm", "int", "40");
    addAttr("Chassis", "mobiliteNeigeCm", "int", "40");
    addAttr("Chassis", "tempsInstallationMin", "int", "15");
    addAttr("Chassis", "tempsDesinstallationMin", "int", "15");

    // CanonsEau
    addAttr("CanonsEau", "canonsDuMarche", "boolean", "true");
    addAttr("CanonsEau", "redondancePartielle", "boolean", "true");
    addAttr("CanonsEau", "debitEauLs", "float", "0");

    // Detection
    addAttr("Detection", "detectionSourcesChaleur", "boolean", "true");
    addAttr("Detection", "verificationExtinction", "boolean", "true");

    // Comms
    addAttr("Comms", "liaisonVoix", "boolean", "true");
    addAttr("Comms", "liaisonCartes", "boolean", "true");
    addAttr("Comms", "lienCOAF", "boolean", "true");
    addAttr("Comms", "lienEAUDAIR", "boolean", "true");

    // Reservoir
    addAttr("Reservoir", "capaciteEauL", "float", "0");
    addAttr("Reservoir", "raccordHydrant", "boolean", "true");
    addAttr("Reservoir", "partageInterVITFEU", "boolean", "true");
    addAttr("Reservoir", "delaiSoutienMaxH", "int", "2");

    // Carburant
    addAttr("Carburant", "capaciteCarburantL", "float", "0");
    addAttr("Carburant", "autonomieHeures", "int", "6");
    addAttr("Carburant", "partageInterVITFEU", "boolean", "true");

    project.save();
    System.out.println("DONE - attributes added. Refresh BDD_VITFEU_Interne to display them.");
  }

  static void addAttr(String blockName, String attrName, String typeName, String defaultValue) {
    try {
      IRPClass block = (IRPClass) pkg.findNestedElement(blockName, "Class");
      if (block == null) {
        System.out.println("Missing block: " + blockName);
        return;
      }
      IRPAttribute attr = null;
      IRPModelElement existing = block.findNestedElement(attrName, "Attribute");
      if (existing != null) {
        attr = (IRPAttribute) existing;
        System.out.println("Exists: " + blockName + "." + attrName);
      } else {
        attr = block.addAttribute(attrName);
        System.out.println("Created: " + blockName + "." + attrName);
      }

      // type
      try {
        IRPModelElement te = pkg.getProject().findNestedElementRecursive(typeName, "Type");
        if (te == null) {
          te = pkg.findNestedElementRecursive(typeName, "Type");
        }
        if (te != null) {
          attr.setType((IRPClassifier) te);
        } else {
          System.out.println("  type not found: " + typeName + " (kept default)");
        }
      } catch (Exception e) {
        System.out.println("  setType failed: " + e.getMessage());
      }

      try {
        attr.setDefaultValue(defaultValue);
      } catch (Exception e) {
        try {
          attr.addStringDefaultValue(defaultValue);
        } catch (Exception e2) {
          System.out.println("  default failed: " + e2.getMessage());
        }
      }
    } catch (Exception e) {
      System.out.println("FAIL " + blockName + "." + attrName + ": " + e.getMessage());
    }
  }
}