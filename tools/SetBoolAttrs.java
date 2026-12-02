import com.telelogic.rhapsody.core.*;
public class SetBoolAttrs {
  public static void main(String[] args) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject project = app.activeProject();
    IRPClassifier boolType = (IRPClassifier) project.findNestedElementRecursive("bool", "Type");
    System.out.println("boolType=" + boolType.getName());

    IRPPackage pkg=null;
    IRPCollection packages=project.getPackages();
    for(int i=1;i<=packages.getCount();i++){
      IRPPackage p=(IRPPackage)packages.getItem(i);
      if("VITFEU_Model".equals(p.getName())) pkg=p;
    }
    String[][] attrs = {
      {"Chassis","baseRoulanteMarche"},
      {"CanonsEau","canonsDuMarche"},
      {"CanonsEau","redondancePartielle"},
      {"Detection","detectionSourcesChaleur"},
      {"Detection","verificationExtinction"},
      {"Comms","liaisonVoix"},
      {"Comms","liaisonCartes"},
      {"Comms","lienCOAF"},
      {"Comms","lienEAUDAIR"},
      {"Reservoir","raccordHydrant"},
      {"Reservoir","partageInterVITFEU"},
      {"Carburant","partageInterVITFEU"}
    };
    for (String[] a: attrs) {
      IRPClass c=(IRPClass)pkg.findNestedElement(a[0],"Class");
      IRPAttribute attr=(IRPAttribute)c.findNestedElement(a[1],"Attribute");
      attr.setType(boolType);
      System.out.println("typed bool: "+a[0]+"."+a[1]);
    }
    project.save();
    System.out.println("DONE");
  }
}