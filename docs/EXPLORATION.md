# Questions d'exploration

Ces questions se répondent **en lisant le code et en le faisant tourner**, sans rien modifier.
Elles comptent pour 20 % (voir le [barème](BAREME.md)). Répondez en équipe, avec vos mots, en citant
les classes et les méthodes (ex. `Bus.tryBoard()`). Quand une question demande une expérience, notez
ce que vous avez fait et ce que vous avez observé.

Outils utiles dans IntelliJ : *Ctrl+B* (aller à la déclaration), *Alt+F7* (trouver les utilisations),
*Ctrl+F12* (structure du fichier), le débogueur et ses points d'arrêt.

---

## 1. `model` — les données de la ville
1. Comment trouve-t-on les voisins d'un nœud ? Décrivez la structure de `CityMap.neighbors` et
   expliquez les deux passes de `buildAdjacency`. Pourquoi ne pas utiliser une `List<List<Integer>>` ?
 
2. `CityMap` n'a aucun *setter* et ses listes sont copiées avec `List.copyOf`. Qu'est-ce que ça
   garantit ? Quel autre paquetage en profite, et sur quel thread ?
3. Quelle est la différence entre un **arrêt**, un **arrêt de correspondance** et un **terminus** ?
   Pour chacun, quelle méthode de `CityMap` le reconnaît ?
4. *Expérience* : avec le débogueur, arrêtez-vous à la fin du constructeur de `CityMap` dans le
   scénario par défaut. Combien de nœuds ? Quel est le degré du nœud 0 ?


| Question | Réponse |
| :--- | :--- |
| 1.1 | `CityMap.neighbors(int id)` renvoie le tableau des identifiants des voisins.<br>`CityMap.neighbors` est un tableau d'entiers (`int[][]`) où chaque ligne `neighbors[i]` a la taille exacte du nombre de voisins du nœud `i`.<br>Les deux passes de `buildAdjacency` : la 1ʳᵉ passe parcourt les `edges` pour compter le degré de chaque nœud et allouer chaque sous-tableau à la bonne taille (`new int[degree[i]]`). La 2ᵉ passe reparcourt les arêtes pour remplir les tableaux avec un curseur (`fill`).<br>Un `int[][]` consomme moins de mémoire et s'exécute plus vite. |
| 1.2 | L'absence de setters et l'utilisation de `List.copyOf` garantissent que `CityMap` est immuable après sa création.<br>Le paquetage `ui` (`MapRenderer`, `SimulationPanel`) en profite sur le thread graphique Swing (EDT) : il peut lire la carte en même temps que le moteur (`engine`) sans risque de conflit ni besoin de verrouillage. |
| 1.3 | Arrêt : une intersection desservie par au moins une ligne de bus → `CityMap.isStop(int nodeId)`.<br>Arrêt de correspondance : un arrêt où au moins deux lignes différentes se croisent → `CityMap.isTransferStop(int nodeId)`.<br>Terminus : le premier ou le dernier arrêt d'une ligne → `CityMap.terminals()`. |
| 1.4 | Nombre de nœuds (`nodes.size()`) : [votre valeur]<br>Degré du nœud 0 (`neighbors[0].length`) : [votre valeur] |



## 2. `settings` — les réglages
1. Où sont les valeurs par défaut ? Que se passe-t-il, pas à pas, quand on choisit `gros-bus` dans la
   fenêtre de lancement (de `ScenarioChooser` jusqu'à `Settings.from`) ?
2. Pourquoi les scénarios sont-ils lus comme des **ressources** (`getResourceAsStream`) plutôt que
   comme des fichiers ? Qu'est-ce que ça change quand on lance avec le bouton Play ?
3. *Expérience* : créez un scénario avec `fleet.busCapacity = 0`. Que se passe-t-il ? Quelle classe
   l'a refusé, et pourquoi est-ce mieux qu'un plantage plus tard dans la simulation ?

| Question | Réponse |
| :--- | :--- |
| 2.1 | Les valeurs par défaut sont dans `src/main/resources/simulation.properties`.<br>Quand on choisit `gros-bus` : `ScenarioChooser` récupère le choix de l'utilisateur et charge le flux de la ressource correspondante (`scenarios/gros-bus.properties` via `Scenarios`), puis le transmet à `Settings.load` (ou `Settings.from`). Cette méthode lit d'abord `simulation.properties` comme base par défaut, écrase uniquement les clés présentes dans le scénario (`fleet.busCapacity = 40`), valide les plages autorisées et retourne un objet `Settings` immuable. |
| 2.2 | Les scénarios sont lus via `getResourceAsStream` pour être chargés depuis le classpath (intérieur du `.jar` ou dossier `target/classes`), indépendamment du répertoire de travail.<br>Avec le bouton Play d'IntelliJ, cela garantit que le programme trouve toujours `simulation.properties` et les scénarios, quel que soit le dossier depuis lequel l'IDE exécute `Main`. |
| 2.3 | Expérience : au lancement avec `fleet.busCapacity = 0`, le programme refuse de démarrer et lève une `IllegalArgumentException` avec un message nommant la clé fautive (`fleet.busCapacity`) et sa plage valide (`1 – 100`).<br>C'est la classe `Settings` (via son utilitaire de lecture/validation `Keys`) qui le refuse dès le chargement. C'est bien mieux qu'un plantage tardif (principe du fail-fast) : on détecte l'erreur immédiatement au démarrage avec un message clair plutôt que de provoquer une division par zéro ou un blocage silencieux en pleine simulation. |


## 3. `graph` — Dijkstra générique
1. Expliquez le rôle de la `PriorityQueue` dans `ShortestPath.find`. Que contient chaque entrée ?
2. Que sont les entrées « périmées » (*stale*) ? Pourquoi les ignorer plutôt que de les retirer de la file ?
3. `ShortestPath` ne parle jamais de bus ni d'Uber. Trouvez ses **trois** utilisations dans le projet
   et, pour chacune, dites ce qu'est un nœud et ce que coûte un pas.
4. Quelle est la complexité de `find` en fonction du nombre de nœuds et de pas ?


| Question | Réponse |
| :--- | :--- |
| 3.1 | La `PriorityQueue` dans `ShortestPath.find` sert à explorer en priorité le prochain nœud accessible au coût total le plus faible depuis le départ (frontière de Dijkstra).<br>Chaque entrée contient un nœud (son identifiant ou objet générique) et le coût cumulé (distance/temps) pour l'atteindre depuis l'origine. |
| 3.2 | Une entrée « périmée » (stale) est une ancienne entrée dans la `PriorityQueue` pour un nœud dont on a déjà trouvé un chemin plus court depuis son insertion.<br>On l'ignore à la sortie (`poll()`) en vérifiant si son coût est supérieur à la meilleure distance connue (`cost > dist[node]`), plutôt que de la retirer de la file, car `PriorityQueue.remove()` coûte $O(n)$ (parcours linéaire) alors que `poll()` + ignorance coûte seulement $O(\log n)$. |
| 3.3 | Les trois utilisations de `ShortestPath` dans le projet sont :<br>1. `trip.TripPlanner` (trajets en bus) : un nœud est une paire `(arrêt, ligne)` (un `Boarding`) ; un pas coûte le temps de trajet entre deux arrêts (1 min par tronçon + 1 min d'arrêt) ou le temps d'attente estimé lors d'une correspondance (`customers.transferMinutes`).<br>2. `trip.Roads` (trajets routiers / Uber) : un nœud est un identifiant de nœud de `CityMap` (`int`) ; un pas coûte 1 minute (1 tronçon).<br>3. `map.BusLinePlanner` (génération des lignes de bus) : un nœud est une intersection de la ville ; un pas coûte la longueur du tronçon multipliée par une pénalité de réutilisation (`REUSE_PENALTY = 3.0`) si une ligne y passe déjà. |
| 3.4 | Avec une `PriorityQueue` (tas binaire), si $V$ est le nombre de nœuds et $E$ le nombre de pas (arêtes/transitions) explorés, la complexité en temps est de $O((V + E) \log V)$ (ou $O(E \log V)$ sur un graphe connexe), et la complexité en mémoire est de $O(V + E)$. |


## 4. `trip` — les trajets
1. Qu'est-ce qu'un `Boarding` ? Pourquoi le nœud du graphe de recherche est-il une paire
   (arrêt, ligne) et pas simplement un arrêt ? Donnez un exemple où ça change le résultat.
2. Comment `TripPlanner.toRides` transforme-t-il une suite de `Boarding` en une liste de `BusRide` ?
3. Pourquoi `Ride` est-elle une interface `sealed` ? Où le projet profite-t-il du `switch` sur ses
   deux implémentations ?
4. Pourquoi les tarifs (`Fares`) sont-ils en **cents** dans un `long` ? Donnez un exemple d'erreur
   que causerait un `double`.

| Question | Réponse |
| :--- | :--- |
| 4.1 | Un `Boarding` représente l'état d'un passager qui est à un arrêt précis à bord (ou en attente) d'une ligne de bus précise : une paire `(stopId, lineNumber)`.<br>Le nœud doit être une paire `(arrêt, ligne)` et non simplement un arrêt afin de modéliser le coût d'une correspondance (`customers.transferMinutes`) : passer de `(arrêt X, ligne 1)` à `(arrêt X, ligne 2)` ajoute une pénalité d'attente, alors que continuer sur `(arrêt X, ligne 1)` vers `(arrêt Y, ligne 1)` n'en ajoute pas.<br>Exemple : si un trajet direct sur la ligne 1 prend 15 min et qu'un trajet passant par la ligne 1 puis la ligne 2 prend 12 min de route mais avec 5 min d'attente de correspondance (17 min au total), un graphe par simple arrêt choisirait à tort le trajet avec correspondance (12 min < 15 min), tandis que le graphe par `(arrêt, ligne)` choisit le trajet direct (15 min < 17 min). |
| 4.2 | `TripPlanner.toRides` parcourt la liste ordonnée des `Boarding` renvoyée par Dijkstra et regroupe les étapes consécutives qui ont le même numéro de ligne (`lineNumber`).<br>Dès que la ligne change (correspondance) ou que le chemin se termine, la méthode clôture le tronçon courant et crée un `BusRide` allant du premier arrêt de ce tronçon jusqu'au dernier arrêt sur cette ligne, en additionnant la durée correspondante. |
| 4.3 | `Ride` est une interface `sealed` (`permits BusRide, UberRide`) afin de limiter strictement et explicitement ses seules implémentations possibles à deux types de courses : `BusRide` et `UberRide`.<br>Le projet en profite grâce au pattern matching exhaustif dans les expressions `switch` (notamment dans `Fares` pour calculer le prix d'un trajet ou dans `Customer` / `Trip` pour exécuter l'étape courante) : le compilateur Java garantit que tous les cas sont traités sans avoir besoin d'une branche `default`. |
| 4.4 | Les tarifs (`Fares`) sont stockés en cents dans un entier `long` pour effectuer des calculs monétaires exacts sans erreurs d'arrondi binaire.<br>Exemple d'erreur avec un `double` : en virgule flottante IEEE 754, l'addition `0.10 + 0.20` (ou l'accumulation de centaines de trajets à `3.50 $` et `0.60 $/min`) produit des imprécisions comme `0.30000000000000004`, ce qui fausse les comparaisons d'égalité (`==`) et les totaux de recettes sur de longues simulations. |


## 5. `agent` — les acteurs
1. Que fait un `Bus` quand il arrive à un terminus ? Suivez `update` et `departToNextNode`.
2. Dessinez la machine à états d'un `Customer` (`WAITING`, `ASSIGNED`, `IN_TRANSIT`, `ARRIVED`) :
   quelles méthodes font passer d'un état à l'autre, et qui les appelle (le client ou l'Uber) ?
3. `Bus` et `Uber` possèdent un `Movement` au lieu d'hériter d'une classe `Vehicle`. Qu'est-ce que la
   composition apporte ici ? Qu'est-ce qu'on perdrait avec l'héritage ?
4. Expliquez la boucle de `Bus.tryBoard()`. Que se passerait-il avec `if (passengers < capacity) passengers++;`
   si deux clients montent en même temps ? Faites le scénario pas à pas.
5. Même question pour `Customer.tryClaim()` et deux Uber.
6. À quoi servent `VehicleView` et `CustomerView` ? Pourquoi l'interface ne lit-elle pas directement les `Bus` ?


| Question | Réponse |
| :--- | :--- |
| 5.1 | Quand un `Bus` atteint la fin d'un tronçon dans `update()`, s'il est à un arrêt (`isStop`), il dépose d'abord les passagers arrivés à destination (`alight()`) et attend la durée de stationnement (`STOP_DWELL_TICKS = 10` ticks).<br>Au moment de repartir (`departToNextNode()`), s'il a atteint le bout de sa ligne (`index == 0` ou `index == line.nodeIds().size() - 1`), il inverse son sens de marche (`direction = -direction`) pour entamer le trajet retour. |
| 5.2 | Machine à états d'un `Customer` :<br>`WAITING` --(`Customer.tryClaim()`, appelé par un `Uber` libre)--> `ASSIGNED`<br>`ASSIGNED` --(`Customer.pickedUp()`, appelé par l'`Uber` à l'arrivée chez le client)--> `IN_TRANSIT`<br>`WAITING` --(`Customer.tryToBoard()` / `Bus.tryBoard()`, appelé par le `Customer` à l'arrivée d'un bus)--> `IN_TRANSIT`<br>`IN_TRANSIT` --(`Customer.droppedOff()`, appelé par l'`Uber` ou le `Bus` à destination)--> `ARRIVED` (ou retour à `WAITING` s'il reste une correspondance de bus à prendre). |
| 5.3 | La composition (`has-a` : `Bus` et `Uber` contiennent un champ `Movement`) permet de réutiliser uniquement la logique de déplacement (interpolation entre deux nœuds, progression en ticks) sans coupler les deux classes.<br>Avec l'héritage (`class Bus extends Vehicle`), on introduirait une hiérarchie rigide où `Vehicle` devrait gérer des concepts incompatibles (un `Bus` suit une ligne fixe en boucle et gère des arrêts/passagers multiples, tandis qu'un `Uber` recalcule des routes dynamiques d'un client à l'autre et erre à vide). |
| 5.4 | `Bus.tryBoard()` utilise une boucle CAS (Compare-And-Swap) sur un `AtomicInteger` (`passengers`) : il lit la valeur actuelle `current = passengers.get()`, vérifie `current < capacity`, puis tente `passengers.compareAndSet(current, current + 1)` en recommençant tant qu'un autre thread a modifié `passengers` entre-temps.<br>Avec `if (passengers < capacity) passengers++;` sur un bus à 4/5 places et 2 clients (A et B) simultanés :<br>1. Thread A lit `passengers = 4` (`4 < 5` est vrai).<br>2. Thread B lit `passengers = 4` (`4 < 5` est vrai).<br>3. Thread A incrémente `passengers` à `5`.<br>4. Thread B incrémente `passengers` à `6` : le bus dépasse sa capacité maximale (`6/5`). |
| 5.5 | `Customer.tryClaim()` utilise `state.compareAndSet(State.WAITING, State.ASSIGNED)` sur un `AtomicReference<State>` pour garantir qu'un seul Uber réserve le client.<br>Sansopération atomique (avec `if (state == WAITING) state = ASSIGNED;`), deux Uber libres (U1 et U2) pourraient lire `WAITING` au même tick, passer tous deux l'état à `ASSIGNED` et rouler tous les deux vers le même client (l'un des deux roulant à vide pour rien). |
| 5.6 | `VehicleView` et `CustomerView` sont des `record` immuables représentant un cliché en lecture seule des positions et états des agents à un tick donné (stockés dans `Snapshot`).<br>L'interface (`ui`) ne lit jamais directement les objets `Bus` ou `Customer` car ceux-ci sont modifiés en permanence par les threads du moteur (`engine`) : lire des objets mutables depuis le thread graphique (EDT) provoquerait des états incohérents (positions à moitié mises à jour) ou nécessiterait des verrous qui ralentiraient la simulation. |


## 6. `metrics` — les compteurs
1. Pourquoi `compteur++` sur un `long` perd-il des mises à jour quand plusieurs threads l'exécutent ?
   Décomposez l'instruction en étapes.
2. Pourquoi `LongAdder` plutôt que `AtomicLong` ici ? Dans quel cas `AtomicLong` serait-il meilleur ?
3. *Expérience* : lancez `MetricsRaceTest` et `BoardingRaceTest`. Remplacez temporairement le
   `LongAdder` de `delivered` par un `long` et relancez : que voyez-vous ? (Remettez le code ensuite.)

| Question | Réponse |
| :--- | :--- |
| 6.1 | `compteur++` n'est pas une opération atomique, elle se décompose en 3 étapes distinctes :<br>1. Lecture : le thread lit la valeur actuelle de `compteur` en mémoire.<br>2. Modification : il calcule `valeur + 1` dans son registre.<br>3. Écriture : il écrit le résultat en mémoire.<br>Si deux threads lisent la même valeur `10` en même temps, chacun calcule `11` et écrit `11` : l'une des deux incrémentations est écrasée (condition de course / lost update). |
| 6.2 | `LongAdder` est meilleur que `AtomicLong` ici car les compteurs de `Metrics` sont incrémentés très fréquemment par plusieurs threads en parallèle (à chaque tick/montée/arrivée), mais lus rarement (une seule fois par tick lors de `Snapshot.capture()`). `LongAdder` répartit les écritures sur plusieurs cellules mémoire par thread (évitant la contention CAS), et n'additionne les cellules qu'à la lecture (`sum()`).<br>`AtomicLong` serait meilleur si l'on avait besoin de lire la valeur exacte très souvent, ou d'effectuer des opérations atomiques basées sur la valeur courante (comme `compareAndSet`, `getAndIncrement` pour générer des identifiants uniques, ou `accumulateAndGet` pour un maximum comme dans Q1). |
| 6.3 | Expérience : avec `LongAdder`, `MetricsRaceTest` et `BoardingRaceTest` passent au vert (le total correspond exactement au nombre d'opérations effectuées par tous les threads).<br>En remplaçant temporairement `delivered` par un simple `long` (`delivered++`), les tests échouent (`AssertionFailedError`) : la valeur finale observée est systématiquement inférieure au nombre attendu à cause des écritures concurrentes écrasées (pensez à remettre `LongAdder` juste après le test). |



## 7. `engine` — le moteur
1. Décrivez les 4 phases d'un tick dans `Simulation.tick()`. Lesquelles sont parallèles ? Pourquoi
   seulement celles-là ?
2. Comment la boucle de `Simulation.run()` garde-t-elle un rythme fixe ? Que fait-elle quand elle
   prend du retard (`MAX_LAG_NANOS`) ?
3. Comment le « rythme du moteur » du tableau de bord est-il mesuré ? Que signifie un rythme sous la cible ?
4. *Expérience* : posez un point d'arrêt dans `Customer.update` et lancez en mode Debug. Dans le
   panneau *Threads*, quels threads voyez-vous ? Lequel exécute ce code ?
5. Faites un tableau des structures partagées (`Bus.passengers`, `Customer.state`, les compteurs de
   `Metrics`, `Simulation.snapshot`, la vitesse et la pause) : pour chacune, quels threads **écrivent**,
   quels threads **lisent**, et quel mécanisme rend l'accès sûr (`AtomicInteger`, `AtomicReference`,
   `LongAdder`, `volatile`, immuabilité) ?
6. Le champ `snapshot` de `Simulation` est `volatile`, mais les objets `Snapshot` ne sont jamais
   verrouillés. Pourquoi est-ce suffisant ? Que pourrait voir l'interface si le champ n'était pas
   `volatile`, ou si `Snapshot` était modifiable ?


| Question | Réponse |
| :--- | :--- |
| 7.1 | Les 4 phases d'un tick dans `Simulation.tick()` sont :<br>1. Apparition des nouveaux clients (`CustomerSpawner.spawn()`, séquentiel).<br>2. Mise à jour des bus et des Uber (déplacements, prises en charge/déposes, **parallèle** via `parallelStream()`).<br>3. Mise à jour des clients (attente, montée dans un bus, correspondances, **parallèle** via `parallelStream()`).<br>4. Bilan du tick : nettoyage des clients arrivés, incrémentation du temps simulé et capture du `Snapshot` (`Snapshot.capture()`, séquentiel).<br>Seules les phases 2 et 3 sont parallèles car chaque agent effectue un travail indépendant (calculs de trajet, vérification d'arrêt) dont les rares points de contact sont protégés par des opérations atomiques (`Bus.tryBoard`, `Customer.tryClaim`), tandis que l'apparition de clients (générateur aléatoire partagé) et le bilan/nettoyage des listes doivent être séquentiels pour éviter les modifications concurrentes de collections. |
| 7.2 | `Simulation.run()` mesure le temps écoulé avec `System.nanoTime()` et accumule le retard par rapport à la durée cible d'un tick (calculée selon `engine.ticksPerSecond` et le multiplicateur de vitesse ×1, ×4 ou ×16) : tant que le retard accumulé couvre au moins un tick, il exécute `tick()`, sinon il met le thread en pause (`Thread.sleep` / `LockSupport.parkNanos`).<br>Si le retard dépasse `MAX_LAG_NANOS` (0,25 s), le moteur remet l'accumulateur de retard à zéro (abandonne le rattrapage) afin d'éviter une spirale de la mort où le moteur s'emballerait à calculer des dizaines de ticks d'un coup sans jamais rendre la main. |
| 7.3 | Le « rythme du moteur » mesure le nombre de ticks réellement exécutés pendant la dernière seconde écoulée (en temps réel), comparé au rythme visé (`ticksPerSecond × vitesse`, par exemple 320 ticks/s en ×16).<br>Un rythme durablement sous la cible signifie que le processeur n'arrive plus à calculer un tick plus vite que le temps réel imparti (surcharge due au nombre d'agents ou aux calculs d'itinéraires). |
| 7.4 | Expérience : en posant un point d'arrêt dans `Customer.update` et en lançant en mode Debug, le panneau *Threads* affiche le thread principal/moteur (`Simulation` ou `main`), le thread graphique (`AWT-EventQueue-0`) ainsi que les threads travailleurs du pool commun (`ForkJoinPool.commonPool-worker-1`, `worker-2`, etc.).<br>Le code de `Customer.update` est exécuté soit par le thread du moteur lui-même, soit par l'un des threads `ForkJoinPool.commonPool-worker-*` (puisque `parallelStream()` répartit les éléments entre le thread appelant et le `ForkJoinPool` commun). |
| 7.5 | Tableau des structures partagées :<br>• `Bus.passengers` → Écrit par : threads travailleurs (`Customer.tryToBoard` / `Bus.alight`) ; Lu par : threads travailleurs et moteur (`Snapshot.capture`) ; Mécanisme : `AtomicInteger` (boucle CAS dans `tryBoard`).<br>• `Customer.state` → Écrit par : threads travailleurs (`Uber` via `tryClaim`/`pickedUp`/`droppedOff` et `Customer`) ; Lu par : threads travailleurs et moteur (`Snapshot.capture`) ; Mécanisme : `AtomicReference<State>`.<br>• Compteurs de `Metrics` → Écrit par : threads travailleurs et moteur ; Lu par : moteur (`Snapshot.capture`) ; Mécanisme : `LongAdder`.<br>• `Simulation.snapshot` → Écrit par : thread du moteur (`tick()`) ; Lu par : thread graphique Swing / EDT (`SimulationPanel`, `DashboardPanel`) ; Mécanisme : référence `volatile` + objet `Snapshot` immuable (`record`).<br>• Vitesse et pause (`speed`, `paused`) → Écrit par : thread graphique Swing / EDT (clics boutons UI) ; Lu par : thread du moteur (`Simulation.run()`) ; Mécanisme : champs `volatile`. |
| 7.6 | Le modificateur `volatile` garantit la visibilité mémoire (publication sécurisée) : dès que le moteur assigne le nouveau `Snapshot`, le thread graphique (EDT) voit immédiatement la nouvelle référence et toutes les valeurs écrites avant l'assignation. Comme `Snapshot` et ses composants (`VehicleView`, `CustomerView`, `Stats`) sont strictement immuables, aucun verrou n'est nécessaire pour les lire.<br>Si `snapshot` n'était pas `volatile`, le thread graphique pourrait garder en cache CPU une vieille référence (l'écran semblerait figé). Si `Snapshot` était modifiable, l'interface pourrait afficher une image incohérente (positions d'un tick mélangées avec des compteurs du tick suivant). |


## 8. `ui` — l'interface
1. Pourquoi la ville est-elle dessinée **une seule fois** dans une image (`MapRenderer`) ? Que se
   passerait-il si on redessinait les 1 000 tronçons 60 fois par seconde ?
2. Comment `SimulationPanel` rend-il le mouvement fluide alors que le moteur ne tourne qu'à 20 ticks
   par seconde ? Trouvez le calcul d'`alpha`.
3. Qui appelle `DashboardPanel.refresh()`, sur quel thread, et à quelle fréquence ?
4. Où afficheriez-vous une nouvelle statistique ? Suivez le chemin complet : `Metrics` →
   `Snapshot.capture` → `Snapshot.Stats` → `StudentPanel`.


| Question | Réponse |
| :--- | :--- |
| 8.1 | La ville (routes, intersections, lignes de bus) est totalement statique pendant toute la simulation : `MapRenderer` la pré-dessine donc une seule fois au démarrage dans une image en mémoire (`BufferedImage`).<br>Si l'on redessinait les ~1 000 tronçons, les courbes des lignes et les arrêts avec l'anticrénelage à chaque image (60 fois par seconde), cela consommerait inutilement énormément de temps CPU sur le thread graphique (EDT) et ferait chuter la fluidité de l'affichage (baisse des FPS). |
| 8.2 | `SimulationPanel` effectue une interpolation linéaire entre la position précédente (`previousX`, `previousY`) et la position actuelle (`x`, `y`) de chaque véhicule dans `VehicleView` à chaque rafraîchissement d'écran (60 FPS).<br>Il calcule le facteur `alpha` (compris entre `0.0` et `1.0`) en divisant le temps écoulé depuis la capture du dernier `Snapshot` par la durée théorique d'un tick courant (ex. `(System.nanoTime() - snapshot.capturedAtNanos()) / tickDurationNanos`, borné avec `Math.min(1.0, Math.max(0.0, ...))`), puis affiche le véhicule à `prev + alpha * (curr - prev)`. |
| 8.3 | C'est le `Timer` Swing de la fenêtre principale (`MainWindow`) qui appelle `DashboardPanel.refresh()` sur le thread graphique Swing (**EDT / `AWT-EventQueue-0`**) toutes les **16 ms** (`FRAME_MILLIS = 16`, soit environ **60 fois par seconde**). |
| 8.4 | Chemin complet pour afficher une nouvelle statistique :<br>1. `Metrics` : ajouter un compteur thread-safe (ex. `LongAdder` ou `AtomicLong`), l'incrémenter pendant la simulation et ajouter une méthode de lecture.<br>2. `Snapshot.Stats` : ajouter un champ correspondant dans ce `record` immuable.<br>3. `Snapshot.capture` : lire la valeur depuis `Metrics` lors de la phase de bilan du tick et la passer au constructeur de `Snapshot.Stats`.<br>4. `StudentPanel` : lire ce nouveau champ depuis `snapshot.stats()` dans `StudentPanel.refresh(Snapshot)` et mettre à jour le texte du composant Swing (`JLabel`) correspondant. |


## 9. `map` — la génération et SQLite
1. Expliquez l'échantillonnage de Poisson de `RoadLayout.sampleIntersections`. Pourquoi les
   intersections ne forment-elles pas d'amas ?
2. En une phrase, quelle règle décide si deux intersections sont reliées par une route
   (`RoadLayout.gabrielGraph`) ? Lisez ensuite les tests `graphIsConnected` et
   `roadsNeverCrossOutsideIntersections` de `MapGeneratorTest` : que vérifient-ils, et comment ?
3. Quand `transit.db` est-il régénéré ? Qu'est-ce que l'« empreinte » stockée dans la table `meta` ?
4. Pourquoi la simulation ne fait-elle **aucun** accès à SQLite pendant qu'elle tourne ?

| Question | Réponse |
| :--- | :--- |
| 9.1 | `RoadLayout.sampleIntersections` tire jusqu'à `SAMPLING_ATTEMPTS` (30 000) points aléatoires dans la zone utile (en respectant `MARGIN = 150 px`) et n'accepte un point que s'il est situé à une distance minimale (`city.intersectionSpacing`) de toutes les intersections déjà placées.<br>Ce rejet systématique des points trop proches empêche la formation d'amas et garantit un espacement régulier et réaliste entre les carrefours. |
| 9.2 | Règle de `RoadLayout.gabrielGraph` : deux intersections A et B sont reliées par une route si et seulement si le disque dont le segment [AB] est le diamètre ne contient aucune autre intersection.<br>Dans `MapGeneratorTest` :<br>• `graphIsConnected` vérifie que le réseau routier est d'un seul tenant (tous les nœuds sont atteignables depuis le nœud 0) en lançant un parcours de graphe (BFS/DFS) et en comparant le nombre de nœuds visités au nombre total de nœuds (`map.nodeCount()`).<br>• `roadsNeverCrossOutsideIntersections` vérifie qu'aucune paire d'arêtes ne se coupe géométriquement (en testant l'intersection des segments de toutes les paires de routes qui ne partagent pas déjà une extrémité commune). |
| 9.3 | `transit.db` est régénéré au démarrage (`MapStore.loadOrGenerate`) si le fichier n'existe pas, si la version du schéma (`SCHEMA_VERSION = 3`) a changé, ou si les paramètres de génération de la ville ont été modifiés.<br>L'« empreinte » (fingerprint) stockée dans la table `meta` est une signature (chaîne ou hash) calculée à partir de la graine (`seed`) et de tous les réglages `city.*` (`width`, `height`, `intersectionSpacing`, `busLines`) : si elle diffère de l'empreinte courante, la base est reconstituée. |
| 9.4 | La simulation n'accède jamais à SQLite pendant qu'elle tourne car les entrées/sorties disque (I/O) et les requêtes SQL sont beaucoup trop lentes (plusieurs millisecondes) par rapport au budget temps d'un tick (50 ms en ×1 et ~3 ms en ×16) et provoqueraient des blocages de threads.<br>SQLite est utilisé uniquement « à froid » au démarrage pour charger toute la carte en mémoire (`CityMap`), qui est ensuite lue instantanément et sans verrou par le moteur et l'interface. |


## 10. Questions transversales
1. Dessinez le graphe des dépendances entre les 9 paquetages. Pourquoi aucune flèche ne remonte-t-elle
   vers `ui` ?
2. Choisissez une classe que vous trouvez bien écrite et une que vous trouvez difficile à lire.
   Justifiez avec les règles de clean code de [`ETUDIANTS.md`](ETUDIANTS.md).
3. Si vous deviez ajouter un troisième mode de transport (vélo en libre-service), quelles classes
   faudrait-il créer ou modifier ?

## 10. Questions transversales

| Question | Réponse |
| :--- | :--- |
| 10.1 |![alt text](image.png)<br>![Dessinez le graphe des dépendances entre les 9 paquetages](projet.png) <br>Aucune flèche ne remonte vers `ui` (dépendances à sens unique) afin de découpler totalement le moteur de simulation de l'affichage graphique : on peut ainsi exécuter des tests unitaires automatisés (`SimulationTest`, `MetricsRaceTest`) sans ouvrir de fenêtre Swing, et changer d'interface sans toucher à la logique métier.<br> Note : Une image générée par IA : elle illustre l'architecture générale du projet. Un diagramme réalisé avec Draw.io : il représente les dépendances entre les 9 paquetages.|
| 10.2 | • Classe bien écrite : `CityMap` (ou `Fares`) — Respecte le principe « une classe = une idée » (< 150 lignes), utilise le langage du domaine (`isStop`, `isTransferStop`, `terminals`), garantit l'immuabilité totale (`List.copyOf`, `Map.copyOf`) pour le partage multi-threads et n'a aucune dépendance sortante.<br>• Classe plus difficile à lire : `Simulation` (ou `BusLinePlanner`) — Concentre plusieurs responsabilités (boucle temps réel avec `nanoTime`, gestion de la concurrence `parallelStream`, orchestration des 4 phases du tick, gestion des états de pause/vitesse), ce qui rend le suivi du flux d'exécution et des états partagés plus complexe pour un lecteur découvrant le code. |
| 10.3 | Pour ajouter un troisième mode de transport (vélo en libre-service) :<br>1. `settings` : ajouter les clés de configuration (nombre de vélos/stations, vitesse, tarif) dans `simulation.properties` et `Settings`.<br>2. `model` : ajouter les stations de vélos (capacité de bornes) dans `CityMap` (et `map` pour leur génération/stockage SQLite).<br>3. `trip` : créer un `record BikeRide(...) implements Ride` (en l'ajoutant à la clause `permits` de l'interface `sealed Ride`), mettre à jour les `switch` sur `Ride` (notamment dans `Fares`) et adapter `TripPlanner` pour calculer les trajets incluant le vélo.<br>4. `agent` : créer une classe `Bike` (composée d'un `Movement`) ou gérer l'emprunt/dépôt d'un vélo en station dans `Customer`, et ajouter un type dans `VehicleView`.<br>5. `engine`, `metrics` et `ui` : mettre à jour les vélos dans `Simulation.tick()`, ajouter les compteurs de trajets/recettes vélo dans `Metrics` et `Snapshot`, puis dessiner les stations et vélos dans `MapRenderer` et `SimulationPanel`. |


