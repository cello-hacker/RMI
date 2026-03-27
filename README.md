# Calculatrice Répartie (RMI) - Projet AR

## Présentation
Ce projet Java implémente une calculatrice scientifique répartie en 3 composants :

- `ServeurBasic` (port 1099) : services RMI basiques (= opérateurs arithmétiques, trigonométrie, logs, PGCD/PPCM)
- `ServeurAdvanced` (port 1100) : services avancés (matrices, systèmes linéaires, optimisation, analyse de fonctions)
- `CalculatriceScientifiqueGUI` : interface Swing qui consomme les deux serveurs via RMI

---

## Contenu des fichiers

- `CalculServiceBasic.java` : interface RMI (arithmétique entière/double, fonctions trigonométriques)
- `CalculServiceBasicImpl.java` : implémentation du serveur basique
- `ServeurBasic.java` : point d'entrée serveur basique

- `CalculServiceAdvanced.java` : interface RMI (matrices, systèmes, LP/ILP, analyse de fonctions)
- `CalculServiceAdvancedImpl.java` : implémentation du serveur avancé
- `ServeurAdvanced.java` : point d'entrée serveur avancé

- `CalculatriceScientifiqueGUI.java` : application Swing multi-onglets et client RMI

---

## Fonctionnalités de la GUI

### 1) Calculatrice scientifique (onglet 🧮)
- Évaluation d'expressions avec: +, -, *, /, ^, sin, cos, tan, sinh, cosh, tanh, log, ln, sqrt
- Constantes π, e
- Opérations additionnelles : x², x³, %, 1/x, ±, parenthèses automatiques
- Historique des calculs
- RMI requiert `ServeurBasic` pour les opérations numériques

### 2) Matrices (onglet ⬛)
- Création de matrices A et B (dimension configurable)
- Opérations : A+B, A×B, det(A), Aᵀ
- Appel RMI : `CalculServiceAdvanced` (addMatrix, multiplyMatrix, determinant)

### 3) Résolution de systèmes (onglet 🔗)
- Construction Ax=b (n jusqu'à 15)
- Résolution par LU + pivot partiel + raffinement
- Retour : solution, conditionnement, résidu
- Appel RMI : `solveLinearSystem`

### 4) Optimisation LP/ILP (onglet 📊)
- Variables, contraintes, direction min/max, entier (ILP)
- Simplexe Big-M et Branch & Bound
- Appel RMI : `solveLinearProgram`

### 5) Conversions d'unités (onglet 🔄)
- Catégories : température, distance, masse, volume, temps, vitesse, pression, énergie
- Conversion automatique via code local (sans RMI)

### 6) Programmation simple (onglet 📝)
- Déclaration de variables nommées
- Formule avec variables puis calcul via parser local + service basique

### 7) Grapheur (onglet 📈)
- Analyse de f(x) + intervalle + points
- calculs: dérivées, zéros, extrema, asymptotes, intégrale
- Appel RMI via `CalculServiceAdvanced` (evalFunction, evalDerivativeArray, findZeros, findExtrema, integrate, findVerticalAsymptotes, findHorizontalAsymptotes)

---

## Exécution (une machine)

1. Compiler :
```powershell
javac *.java
```

2. Lancer serveurs (2 terminaux) :
```powershell
java ServeurBasic
java ServeurAdvanced
```

3. Lancer GUI (troisième terminal) :
```powershell
java CalculatriceScientifiqueGUI
```

---

## Exécution répartie (3 machines)

### Option 1 : serveur unique, 3 GUIs
- Machine A (serveurs) :
  - `java ServeurBasic`
  - `java ServeurAdvanced`
- Machines B, C, D (clients) :
  - modifier dans `CalculatriceScientifiqueGUI` :
    - `hostServerBasic = "<IP_Machine_A>"`
    - `hostServerAdvanced = "<IP_Machine_A>"`
  - lancer `java CalculatriceScientifiqueGUI`

### Option 2 : serveur distribué (1 par machine)
- Machine A : `ServeurBasic` (1099)
- Machine B : `ServeurAdvanced` (1100)
- Machine C : `GUI` (pointant vers IP A et B)

---

## Débogage rapide

- SI connexion impossible -> vérifier IP+port et firewalls (1099, 1100)
- SI partage sur réseau -> DNS ou IP fixe
- SI exception calcul -> input invalide, division par zéro ou matrices non compatibles

---

## Astuce de lancement Windows

`start-all.bat`
```bat
start cmd /k java ServeurBasic
start cmd /k java ServeurAdvanced
start cmd /k java CalculatriceScientifiqueGUI
```

---

## Notes importantes

- `ServeurBasic` et `ServeurAdvanced` doivent être actifs avant GUI
- Les services sont liés via RMI `rebind` avec les noms `CalculServiceBasic` et `CalculServiceAdvanced`
- `CalculatriceScientifiqueGUI` effectue automatiquement la reconnexion et affiche l’état en bas de fenêtre
