import com.telelogic.rhapsody.core.*;
public class ListPkg {
  public static void main(String[] a) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject p = app.activeProject();
    IRPPackage pkg=null;
    IRPCollection pkgs=p.getPackages();
    for(int i=1;i<=pkgs.getCount();i++){ IRPPackage x=(IRPPackage)pkgs.getItem(i); if("VITFEU_Model".equals(x.getName())) pkg=x; }
    IRPCollection all = pkg.getNestedElementsRecursive();
    System.out.println("recursive="+all.getCount());
    for(int i=1;i<=all.getCount();i++){
      IRPModelElement e=(IRPModelElement)all.getItem(i);
      String meta=e.getMetaClass();
      if(meta.contains("Diagram")||meta.contains("Flow")||meta.contains("State")||meta.contains("Sequence")||meta.contains("ObjectModel")||meta.contains("Structure")||meta.equals("Requirement")){
        System.out.println(meta+" :: "+e.getName()+" (owner="+e.getOwner().getName()+")");
      }
    }
  }
}