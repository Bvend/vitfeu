import com.telelogic.rhapsody.core.*;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the VITFEU SysML model elements and 6 diagrams in the active Rhapsody project.
 */
public class VitfeuRhapsodyBuilder {

    private static IRPApplication app;
    private static IRPProject project;
    private static IRPPackage pkg;

    public static void main(String[] args) {
        try {
            String dll = "C:\\Rhapsody\\Share\\JavaAPI\\rhapsody.dll";
            if (new File(dll).exists()) {
                System.load(dll);
            }
            app = RhapsodyAppServer.getActiveRhapsodyApplication();
            if (app == null) {
                throw new IllegalStateException("No active Rhapsody application. Open Rhapsody first.");
            }
            project = app.activeProject();
            if (project == null) {
                String path = "c:\\Users\\e31884u\\Desktop\\vitfeu\\rhapsody-vitfeu\\rhapsody-vitfeu.rpyx";
                app.openProject(path);
                project = app.activeProject();
            }
            System.out.println("Project: " + project.getName());

            pkg = findOrCreatePackage("VITFEU_Model");
            cleanupProbes(pkg);

            Map<String, IRPClass> blocks = createBlocks();
            Map<String, IRPActor> actors = createActors();
            Map<String, IRPRequirement> reqs = createRequirements();
            createCompositions(blocks);
            createSatisfyLinks(reqs, blocks, actors);

            createRequirementsDiagram(reqs, blocks);
            createBdd(blocks, actors);
            createIbd(blocks);
            safe("activity", () -> createActivityDiagram());
            safe("sequence", () -> createSequenceDiagram(blocks, actors));
            safe("state", () -> createStateDiagram(blocks.get("VITFEU")));

            project.save();
            System.out.println("DONE: model + 6 diagrams saved.");
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void safe(String label, Runnable r) {
        try {
            r.run();
        } catch (Throwable t) {
            System.out.println("ERROR in " + label + ": " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static IRPPackage findOrCreatePackage(String name) {
        IRPCollection packages = project.getPackages();
        for (int i = 1; i <= packages.getCount(); i++) {
            IRPPackage p = (IRPPackage) packages.getItem(i);
            if (name.equals(p.getName())) {
                return p;
            }
        }
        return project.addPackage(name);
    }

    private static void cleanupProbes(IRPPackage p) {
        String[] junk = {
            "ProbeBlock", "ProbeReq", "ProbeActor", "ABlock", "BBlock",
            "TmpOwner", "TmpPart", "TmpSD", "TmpAct", "TmpBDD", "TmpSeq",
            "ProbeD_ObjectModelDiagram", "ProbeD_UseCaseDiagram", "ProbeD_ActivityDiagram",
            "ProbeD_SequenceDiagram", "ProbeD_Block_Definition_Diagram", "ProbeD_Requirements_Diagram",
            "API_Probe_Block", "API_Probe_Req", "API_Probe_Actor", "block",
            "ProbeACT", "ProbeSTM", "TmpCollab"
        };
        for (String n : junk) {
            deleteNestedByName(p, n);
        }
        // Also remove probe statechart under VITFEU if present
        try {
            IRPClass vit = (IRPClass) p.findNestedElement("VITFEU", "Class");
            if (vit != null) {
                IRPModelElement probe = vit.findNestedElement("ProbeSTM", "Statechart");
                if (probe != null) {
                    probe.deleteFromProject();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void deleteNestedByName(IRPPackage p, String name) {
        String[] metas = {
            "Class", "Actor", "Requirement", "ObjectModelDiagram", "ActivityDiagram",
            "SequenceDiagram", "UseCaseDiagram", "StructureDiagram", "Collaboration", "Object",
            "Flowchart", "Statechart"
        };
        for (String meta : metas) {
            try {
                IRPModelElement el = p.findNestedElement(name, meta);
                if (el != null) {
                    el.deleteFromProject();
                    System.out.println("Deleted leftover: " + name);
                    return;
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static IRPClass addBlock(String name) {
        IRPModelElement existing = pkg.findNestedElement(name, "Class");
        if (existing != null) {
            return (IRPClass) existing;
        }
        IRPClass c = pkg.addClass(name);
        c.addStereotype("Block", "Class");
        return c;
    }

    private static Map<String, IRPClass> createBlocks() {
        String[] names = {"VITFEU", "Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};
        Map<String, IRPClass> map = new LinkedHashMap<>();
        for (String n : names) {
            map.put(n, addBlock(n));
            System.out.println("Block: " + n);
        }
        return map;
    }

    private static Map<String, IRPActor> createActors() {
        String[] names = {"COAF", "EAUDAIR", "Operateur", "Hydrant", "Autre_VITFEU"};
        Map<String, IRPActor> map = new LinkedHashMap<>();
        for (String n : names) {
            IRPModelElement existing = pkg.findNestedElement(n, "Actor");
            IRPActor a = existing != null ? (IRPActor) existing : pkg.addActor(n);
            map.put(n, a);
            System.out.println("Actor: " + n);
        }
        return map;
    }

    private static Map<String, IRPRequirement> createRequirements() {
        String[][] data = {
            {"req-detection-01", "RF.01", "Le systeme VITFEU doit detecter les sources de chaleur sur la zone d'intervention."},
            {"req-detection-02", "RF.02", "Le systeme VITFEU doit permettre de verifier que le feu est eteint."},
            {"req-soutien-01", "RF.03", "Une unite VITFEU doit pouvoir soutenir une autre unite VITFEU (eau / carburant) en moins de 2 heures."},
            {"req-autonomie-01", "RP.01", "Le systeme doit disposer d'une autonomie carburant d'au moins 6 heures d'operation continue."},
            {"req-mobilite-01", "RP.02", "Le systeme doit offrir un rayon d'action d'au moins 100 km."},
            {"req-deploiement-01", "RP.03", "L'installation sur site doit etre realisable en 15 minutes ou moins."},
            {"req-deploiement-02", "RP.04", "La desinstallation doit etre realisable en 15 minutes ou moins."},
            {"req-interface-01", "RI.01", "Le systeme doit assurer une liaison voix et cartes avec le COAF, EAUDAIR et les autres VITFEU."},
            {"req-interface-02", "RI.02", "Le systeme doit pouvoir se raccorder aux hydrants fixes preinstalles sur le territoire."},
            {"req-disponibilite-01", "RD.01", "Une partie du materiel de lutte doit etre redondante pour tolerer des pannes materielles."},
            {"req-mobilite-02", "RE.01", "Le systeme doit rester mobile dans 40 cm d'eau et 40 cm de neige."},
            {"req-operateurs-01", "RH.01", "Le systeme doit etre operable avec au moins 4 operateurs."},
            {"req-operateurs-02", "RH.02", "L'operation doit respecter les regles de securite applicables."},
            {"req-contrainte-01", "RC.01", "Le chassis et le moteur doivent etre issus d'une base roulante industrielle du marche."},
            {"req-contrainte-02", "RC.02", "Les canons a eau doivent etre des equipements du marche."}
        };
        Map<String, IRPRequirement> map = new LinkedHashMap<>();
        for (String[] row : data) {
            IRPModelElement existing = pkg.findNestedElement(row[0], "Requirement");
            IRPRequirement r = existing != null
                    ? (IRPRequirement) existing
                    : (IRPRequirement) pkg.addNewAggr("Requirement", row[0]);
            try {
                r.setRequirementID(row[1]);
            } catch (Exception ignored) {
            }
            try {
                r.setSpecification(row[2]);
            } catch (Exception e) {
                try {
                    r.setBody(row[2]);
                } catch (Exception ignored) {
                }
            }
            map.put(row[0], r);
            System.out.println("Requirement: " + row[0]);
        }
        return map;
    }

    private static void createCompositions(Map<String, IRPClass> blocks) {
        IRPClass vitfeu = blocks.get("VITFEU");
        String[] parts = {"Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"};
        for (String part : parts) {
            try {
                vitfeu.addRelationTo(
                        blocks.get(part),
                        "its" + part,
                        "Composition",
                        "1",
                        "theVITFEU",
                        "Association",
                        "1",
                        ""
                );
                System.out.println("Composition VITFEU -> " + part);
            } catch (Exception e) {
                System.out.println("Composition failed for " + part + ": " + e.getMessage());
            }
        }
    }

    private static void createSatisfyLinks(
            Map<String, IRPRequirement> reqs,
            Map<String, IRPClass> blocks,
            Map<String, IRPActor> actors
    ) {
        linkSatisfy(blocks.get("Detection"), reqs.get("req-detection-01"));
        linkSatisfy(blocks.get("Detection"), reqs.get("req-detection-02"));
        linkSatisfy(blocks.get("Reservoir"), reqs.get("req-soutien-01"));
        linkSatisfy(blocks.get("Carburant"), reqs.get("req-soutien-01"));
        linkSatisfy(blocks.get("Carburant"), reqs.get("req-autonomie-01"));
        linkSatisfy(blocks.get("Chassis"), reqs.get("req-mobilite-01"));
        linkSatisfy(blocks.get("Chassis"), reqs.get("req-mobilite-02"));
        linkSatisfy(blocks.get("Chassis"), reqs.get("req-deploiement-01"));
        linkSatisfy(blocks.get("Chassis"), reqs.get("req-deploiement-02"));
        linkSatisfy(blocks.get("Chassis"), reqs.get("req-contrainte-01"));
        linkSatisfy(blocks.get("CanonsEau"), reqs.get("req-contrainte-02"));
        linkSatisfy(blocks.get("CanonsEau"), reqs.get("req-disponibilite-01"));
        linkSatisfy(blocks.get("Comms"), reqs.get("req-interface-01"));
        linkSatisfy(blocks.get("Reservoir"), reqs.get("req-interface-02"));
        linkSatisfy(blocks.get("VITFEU"), reqs.get("req-operateurs-01"));
        linkSatisfy(blocks.get("VITFEU"), reqs.get("req-operateurs-02"));
    }

    private static void linkSatisfy(IRPModelElement from, IRPRequirement req) {
        if (from == null || req == null) {
            return;
        }
        try {
            IRPDependency dep = from.addDependencyTo(req);
            try {
                dep.addStereotype("satisfy", "Dependency");
            } catch (Exception e) {
                try {
                    dep.addStereotype("Satisfy", "Dependency");
                } catch (Exception ignored) {
                }
            }
            System.out.println("satisfy: " + from.getName() + " -> " + req.getName());
        } catch (Exception e) {
            System.out.println("satisfy failed " + from.getName() + " -> " + req.getName() + ": " + e.getMessage());
        }
    }

    private static IRPCollection collectionOf(IRPModelElement... elements) {
        IRPCollection col = app.createNewCollection();
        for (IRPModelElement el : elements) {
            if (el != null) {
                col.addItem(el);
            }
        }
        return col;
    }

    private static IRPCollection collectionOf(Iterable<? extends IRPModelElement> elements) {
        IRPCollection col = app.createNewCollection();
        for (IRPModelElement el : elements) {
            if (el != null) {
                col.addItem(el);
            }
        }
        return col;
    }

    private static void placeNodes(IRPDiagram diagram, List<IRPModelElement> elements, int startX, int startY, int w, int h, int gapX, int gapY, int perRow) {
        int i = 0;
        for (IRPModelElement el : elements) {
            int row = i / perRow;
            int col = i % perRow;
            int x = startX + col * (w + gapX);
            int y = startY + row * (h + gapY);
            try {
                diagram.addNewNodeForElement(el, x, y, w, h);
            } catch (Exception e) {
                System.out.println("place failed " + el.getName() + ": " + e.getMessage());
            }
            i++;
        }
    }

    private static void createRequirementsDiagram(Map<String, IRPRequirement> reqs, Map<String, IRPClass> blocks) {
        IRPDiagram d = findOrCreateDiagram(pkg, "Requirements Diagram", "REQ_VITFEU");
        List<IRPModelElement> elems = new ArrayList<>();
        elems.addAll(reqs.values());
        elems.add(blocks.get("VITFEU"));
        elems.add(blocks.get("Detection"));
        elems.add(blocks.get("Chassis"));
        elems.add(blocks.get("Comms"));
        elems.add(blocks.get("CanonsEau"));
        elems.add(blocks.get("Reservoir"));
        elems.add(blocks.get("Carburant"));
        placeNodes(d, elems, 40, 40, 220, 80, 30, 20, 4);
        try {
            d.populateDiagram(collectionOf(elems), app.createNewCollection(), "fromto");
        } catch (Exception e) {
            System.out.println("REQ populate: " + e.getMessage());
        }
        System.out.println("Diagram: REQ_VITFEU");
    }

    private static void createBdd(Map<String, IRPClass> blocks, Map<String, IRPActor> actors) {
        IRPDiagram d = findOrCreateDiagram(pkg, "Block Definition Diagram", "BDD_VITFEU_Contexte");
        List<IRPModelElement> elems = new ArrayList<>();
        elems.addAll(blocks.values());
        elems.addAll(actors.values());
        placeNodes(d, elems, 40, 40, 160, 90, 40, 40, 4);
        try {
            IRPCollection relTypes = app.createNewCollection();
            relTypes.setSize(1);
            relTypes.setString(1, "Association");
            d.populateDiagram(collectionOf(elems), relTypes, "fromto");
        } catch (Exception e) {
            System.out.println("BDD populate: " + e.getMessage());
        }
        System.out.println("Diagram: BDD_VITFEU_Contexte");
    }

    private static void createIbd(Map<String, IRPClass> blocks) {
        IRPClass vitfeu = blocks.get("VITFEU");
        IRPDiagram d;
        IRPModelElement existing = vitfeu.findNestedElement("IBD_VITFEU", "StructureDiagram");
        if (existing != null) {
            d = (IRPDiagram) existing;
        } else {
            d = (IRPDiagram) vitfeu.addNewAggr("StructureDiagram", "IBD_VITFEU");
        }

        // Ports on subsystems for a readable IBD
        addPort(blocks.get("Comms"), "pRadio");
        addPort(blocks.get("Reservoir"), "pEau");
        addPort(blocks.get("Carburant"), "pFuel");
        addPort(blocks.get("CanonsEau"), "pCanon");
        addPort(blocks.get("Detection"), "pSense");
        addPort(blocks.get("Chassis"), "pMobilite");
        addPort(vitfeu, "pExtComms");
        addPort(vitfeu, "pHydrant");

        List<IRPModelElement> parts = new ArrayList<>();
        // Prefer showing nested parts/objects if created by composition; fallback to blocks
        for (String n : new String[]{"Chassis", "CanonsEau", "Detection", "Comms", "Reservoir", "Carburant"}) {
            parts.add(blocks.get(n));
        }
        placeNodes(d, parts, 60, 60, 150, 100, 40, 40, 3);
        System.out.println("Diagram: IBD_VITFEU");
    }

    private static void addPort(IRPClass block, String portName) {
        try {
            IRPModelElement existing = block.findNestedElement(portName, "Port");
            if (existing == null) {
                block.addNewAggr("Port", portName);
            }
        } catch (Exception e) {
            System.out.println("Port " + portName + " on " + block.getName() + ": " + e.getMessage());
        }
    }

    private static void createActivityDiagram() {
        IRPFlowchart fc;
        IRPModelElement existing = pkg.findNestedElement("ACT_Intervention_Feu_Foret", "Flowchart");
        if (existing != null) {
            fc = (IRPFlowchart) existing;
        } else {
            fc = pkg.addActivityDiagram();
            try {
                fc.setName("ACT_Intervention_Feu_Foret");
            } catch (Exception ignored) {
            }
        }

        // States must be owned by the flowchart/statechart, not by ROOT.
        String[] steps = {
            "Alerte_COAF", "En_route", "Deploiement", "Detection_foyers",
            "Combat_arrosage", "Coordination", "Verif_extinction", "Repli"
        };
        List<IRPState> actions = new ArrayList<>();
        for (String step : steps) {
            IRPState st = findStateOnChart(fc, step);
            if (st == null) {
                st = (IRPState) fc.addNewAggr("State", step);
            }
            actions.add(st);
            System.out.println("Activity action: " + step);
        }
        for (int i = 0; i < actions.size() - 1; i++) {
            linkStates(actions.get(i), actions.get(i + 1));
        }

        try {
            fc.populateDiagram(collectionOf(actions), app.createNewCollection(), "fromto");
        } catch (Exception e) {
            try {
                IRPActivityDiagram d = fc.getFlowchartDiagram();
                List<IRPModelElement> elems = new ArrayList<>(actions);
                placeNodes(d, elems, 60, 60, 180, 70, 40, 40, 4);
            } catch (Exception e2) {
                System.out.println("Activity layout: " + e2.getMessage());
            }
        }
        System.out.println("Diagram: ACT_Intervention_Feu_Foret");
    }

    private static void createSequenceDiagram(Map<String, IRPClass> blocks, Map<String, IRPActor> actors) {
        // Ensure operations exist (useful as named interactions even if messages are graphical)
        ensureOperation(blocks.get("VITFEU"), "recevoirMission");
        ensureOperation(blocks.get("VITFEU"), "deployer");
        ensureOperation(blocks.get("VITFEU"), "arroser");
        ensureOperation(blocks.get("VITFEU"), "coordonner");
        ensureOperation(blocks.get("Detection"), "detecterFoyers");
        ensureOperation(blocks.get("Detection"), "verifierExtinction");

        IRPSequenceDiagram sd;
        IRPModelElement existingSd = pkg.findNestedElement("SEQ_Intervention_Feu_Foret", "SequenceDiagram");
        if (existingSd != null) {
            sd = (IRPSequenceDiagram) existingSd;
        } else {
            sd = pkg.addSequenceDiagram("SEQ_Intervention_Feu_Foret");
        }

        // Place lifelines for the intervention scenario participants
        IRPModelElement[] lifelines = {
            actors.get("COAF"),
            actors.get("Operateur"),
            blocks.get("VITFEU"),
            blocks.get("Detection"),
            actors.get("EAUDAIR")
        };
        int x = 60;
        List<IRPGraphNode> nodes = new ArrayList<>();
        for (IRPModelElement el : lifelines) {
            try {
                IRPGraphNode n = sd.addNewNodeForElement(el, x, 40, 120, 400);
                nodes.add(n);
                x += 160;
            } catch (Exception e) {
                System.out.println("Lifeline failed " + el.getName() + ": " + e.getMessage());
            }
        }

        // Native message edges are unstable via API; lifelines + operations are created.
        // User can draw named messages in Rhapsody from the existing operations.
        System.out.println("Diagram: SEQ_Intervention_Feu_Foret (lifelines ready)");
    }

    private static IRPOperation ensureOperation(IRPClass owner, String name) {
        try {
            IRPModelElement existing = owner.findNestedElement(name, "Operation");
            if (existing != null) {
                return (IRPOperation) existing;
            }
        } catch (Exception ignored) {
        }
        return owner.addOperation(name);
    }

    private static void createStateDiagram(IRPClass vitfeu) {
        IRPStatechart sc = null;
        try {
            IRPModelElement existing = vitfeu.findNestedElement("STM_VITFEU_Modes", "Statechart");
            if (existing != null) {
                sc = (IRPStatechart) existing;
            }
        } catch (Exception ignored) {
        }
        if (sc == null) {
            try {
                IRPModelElement existing = vitfeu.findNestedElement("statechart", "Statechart");
                if (existing != null) {
                    sc = (IRPStatechart) existing;
                }
            } catch (Exception ignored) {
            }
        }
        if (sc == null) {
            sc = vitfeu.addStatechart();
            try {
                sc.setName("STM_VITFEU_Modes");
            } catch (Exception ignored) {
            }
        }

        String[] modes = {"En_base", "En_route", "Deploye", "Combat", "Retour", "Panne"};
        Map<String, IRPState> states = new LinkedHashMap<>();
        for (String mode : modes) {
            IRPState st = findStateOnChart(sc, mode);
            if (st == null) {
                st = (IRPState) sc.addNewAggr("State", mode);
            }
            states.put(mode, st);
            System.out.println("State: " + mode);
        }

        linkStates(states.get("En_base"), states.get("En_route"));
        linkStates(states.get("En_route"), states.get("Deploye"));
        linkStates(states.get("Deploye"), states.get("Combat"));
        linkStates(states.get("Combat"), states.get("Retour"));
        linkStates(states.get("Retour"), states.get("En_base"));
        // transversal panne
        linkStates(states.get("En_route"), states.get("Panne"));
        linkStates(states.get("Deploye"), states.get("Panne"));
        linkStates(states.get("Combat"), states.get("Panne"));
        linkStates(states.get("Panne"), states.get("Retour"));

        try {
            IRPCollection elems = collectionOf(states.values());
            sc.populateDiagram(elems, app.createNewCollection(), "fromto");
        } catch (Exception e) {
            try {
                IRPDiagram std = sc.getStatechartDiagram();
                List<IRPModelElement> list = new ArrayList<>(states.values());
                placeNodes(std, list, 60, 60, 140, 70, 40, 40, 3);
            } catch (Exception e2) {
                System.out.println("Statechart layout: " + e2.getMessage());
            }
        }
        System.out.println("Diagram: STM_VITFEU_Modes");
    }

    private static void linkStates(IRPState from, IRPState to) {
        if (from == null || to == null) {
            return;
        }
        try {
            from.addTransition(to);
            System.out.println("Transition: " + from.getName() + " -> " + to.getName());
        } catch (Exception e) {
            System.out.println("Transition " + from.getName() + " -> " + to.getName() + ": " + e.getMessage());
        }
    }

    private static IRPState findStateOnChart(IRPModelElement chart, String name) {
        try {
            IRPModelElement existing = chart.findNestedElement(name, "State");
            if (existing != null) {
                return (IRPState) existing;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static IRPDiagram findOrCreateDiagram(IRPPackage p, String type, String name) {
        String[] metas = {"ObjectModelDiagram", "StructureDiagram", "ActivityDiagram", "SequenceDiagram"};
        for (String meta : metas) {
            IRPModelElement existing = p.findNestedElement(name, meta);
            if (existing != null) {
                return (IRPDiagram) existing;
            }
        }
        return (IRPDiagram) p.addNewAggr(type, name);
    }
}
