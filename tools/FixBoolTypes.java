import com.telelogic.rhapsody.core.*;
public class FixBoolTypes {
  public static void main(String[] args) throws Exception {
    System.load("C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll");
    IRPApplication app = RhapsodyAppServer.getActiveRhapsodyApplication();
    IRPProject project = app.activeProject();
    // discover boolean-like types
    IRPCollection all = project.getNestedElementsRecursive();
    for (int i=1;i<=all.getCount();i++) {
      IRPModelElement e=(IRPModelElement)all.getItem(i);
      if (!"Type".equals(e.getMetaClass())) continue;
      String n=e.getName().toLowerCase();
      if (n.contains("bool") || n.equals("bit") || n.equals("logical")) {
        System.out.println("Type candidate: " + e.getName() + " owner=" + e.getOwner().getName());
      }
    }
    // also list a few primitives
    for (int i=1;i<=all.getCount();i++) {
      IRPModelElement e=(IRPModelElement)all.getItem(i);
      if (!"Type".equals(e.getMetaClass())) continue;
      String n=e.getName();
      if (n.equals("int")||n.equals("float")||n.equals("double")||n.equals("bool")||n.equals("boolean")||n.equals("Boolean")||n.equals("char")||n.equals("string")||n.equals("String")) {
        System.out.println("Primitive: " + n);
      }
    }
  }
}