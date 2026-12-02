# VITFEU — Contenu du modèle (phase 1)

Source de vérité avant remplissage StkRD / SysRD et avant les diagrammes Rhapsody.

Sources : `VITFEU Needs Solutions.pptx`, `VITFEU Requirements Sol.pptx`.

Scénario unique : **intervention feu de forêt**.

---

## 1. Exigences (15)

| ID modèle | SysRD | StkRD | Section SysRD | Libellé |
|-----------|-------|-------|---------------|---------|
| req-detection-01 | RF.01 | SS.01 | 3.1 Functional | Le système VITFEU doit détecter les sources de chaleur sur la zone d’intervention. |
| req-detection-02 | RF.02 | SS.02 | 3.1 Functional | Le système VITFEU doit permettre de vérifier que le feu est éteint. |
| req-soutien-01 | RF.03 | SS.03 | 3.1 Functional | Une unité VITFEU doit pouvoir soutenir une autre unité VITFEU (eau / carburant) en moins de 2 heures. |
| req-autonomie-01 | RP.01 | SP.01 | 3.2 Performance | Le système doit disposer d’une autonomie carburant d’au moins 6 heures d’opération continue. |
| req-mobilite-01 | RP.02 | SP.02 | 3.2 Performance | Le système doit offrir un rayon d’action d’au moins 100 km. |
| req-deploiement-01 | RP.03 | SP.03 | 3.2 Performance | L’installation sur site doit être réalisable en 15 minutes ou moins. |
| req-deploiement-02 | RP.04 | SP.04 | 3.2 Performance | La désinstallation doit être réalisable en 15 minutes ou moins. |
| req-interface-01 | RI.01 | SI.01 | 3.3 Interface | Le système doit assurer une liaison voix et cartes avec le COAF, EAUDAIR et les autres VITFEU. |
| req-interface-02 | RI.02 | SI.02 | 3.3 Interface | Le système doit pouvoir se raccorder aux hydrants fixes préinstallés sur le territoire. |
| req-disponibilite-01 | RD.01 | SD.01 | 3.4.2 Dependability | Une partie du matériel de lutte doit être redondante pour tolérer des pannes matérielles. |
| req-mobilite-02 | RE.01 | SE.01 | 3.4.3 Environmental | Le système doit rester mobile dans 40 cm d’eau et 40 cm de neige. |
| req-operateurs-01 | RH.01 | SH.01 | 3.4.6 Human factors | Le système doit être opérable avec au moins 4 opérateurs. |
| req-operateurs-02 | RH.02 | SH.02 | 3.4.6 Human factors | L’opération doit respecter les règles de sécurité applicables. |
| req-contrainte-01 | RC.01 | SC.01 | 3.5 Constraints | Le châssis et le moteur doivent être issus d’une base roulante industrielle du marché. |
| req-contrainte-02 | RC.02 | SC.02 | 3.5 Constraints | Les canons à eau doivent être des équipements du marché. |

### Liens exigences → blocs (aperçu satisfy / refine)

| Exigence | Blocs / acteurs |
|----------|-----------------|
| req-autonomie-01 | Chassis, Carburant |
| req-mobilite-01 | Chassis, Carburant |
| req-mobilite-02 | Chassis |
| req-operateurs-01, req-operateurs-02 | Operateur, Chassis |
| req-deploiement-01, req-deploiement-02 | Chassis, Operateur |
| req-soutien-01 | Reservoir, Carburant, Autre_VITFEU |
| req-detection-01, req-detection-02 | Detection |
| req-interface-01 | Comms, COAF, EAUDAIR, Autre_VITFEU |
| req-interface-02 | Reservoir, Hydrant |
| req-disponibilite-01 | CanonsEau, Reservoir |
| req-contrainte-01 | Chassis |
| req-contrainte-02 | CanonsEau |

---

## 2. Blocs et acteurs

### Système

- **VITFEU** — unité mobile terrestre de lutte contre les incendies, composante du système SOLFER.

### Sous-systèmes

| Bloc | Rôle |
|------|------|
| Chassis | Base roulante, moteur, mobilité, installation |
| CanonsEau | Projection d’eau / lutte |
| Detection | Détection chaleur et vérification d’extinction |
| Comms | Voix et cartes avec COAF, EAUDAIR, autres VITFEU |
| Reservoir | Stockage et transfert d’eau ; raccord hydrant |
| Carburant | Stockage et transfert de carburant ; autonomie |

### Acteurs externes

| Acteur | Rôle |
|--------|------|
| COAF | Centre de coordination anti-feu (mission, cartes, coordination) |
| EAUDAIR | Avions arroseurs du système SOLFER |
| Operateur | Personnel qui conduit et opère VITFEU (≥ 4) |
| Hydrant | Points d’eau fixes du territoire |
| Autre_VITFEU | Autre unité de la flotte (partage eau / carburant) |

### Contexte SOLFER

SOLFER = COAF + EAUDAIR + flotte VITFEU. Disponible 24 h / 24 pour feux d’habitation et de forêts sur le département.

---

## 3. Scénario — Intervention feu de forêt

1. **Alerte** — Le COAF envoie la mission et les cartes à VITFEU.
2. **En route** — Déplacement vers la zone (Chassis, Carburant).
3. **Déploiement** — Installation ≤ 15 min ; opérateurs en poste.
4. **Détection** — Localisation des foyers (Detection).
5. **Combat** — Arrosage (CanonsEau + Reservoir) ; éventuel raccord Hydrant ou partage avec Autre_VITFEU.
6. **Coordination** — Voix / cartes avec COAF et EAUDAIR (Comms).
7. **Vérification extinction** — Detection confirme la fin de feu.
8. **Repli** — Désinstallation ≤ 15 min et retour.

### Modes d’état

`En_base` → `En_route` → `Deploye` → `Combat` → `Retour` (+ `Panne` transversal).

---

## 4. Placeholders diagrammes (phase 3)

À insérer ensuite dans StkRD / SysRD :

1. Requirements Diagram
2. Block Definition Diagram (BDD)
3. Internal Block Diagram (IBD)
4. Activity Diagram
5. Sequence Diagram
6. State Diagram
