# Régler une simulation

Tout ce qui définit **une simulation** (la ville, la flotte, les clients, les tarifs, la vitesse) se
règle dans un **scénario**, sans toucher au code.

> Les constantes *internes* du code (celles qu'on ne change que pour modifier le modèle lui-même)
> sont décrites à part, dans [`CONSTANTES.md`](CONSTANTES.md).

## Lancer un scénario

**Avec le bouton Play** : lancez `Main` (▶ à côté de `public static void main`). Une fenêtre propose
les scénarios fournis ; choisissez-en un et cliquez sur **Lancer**. **Autre fichier…** ouvre un
fichier de scénario de votre choix.

**Avec Maven**, en ligne de commande :

```bash
mvn compile exec:java
```

```bash
mvn compile exec:java -Dexec.args="chemin/vers/mon-scenario.properties"
```

## Créer son scénario

1. Copiez un fichier de `src/main/resources/scenarios/` sous un nouveau nom, par exemple
   `heure-de-pointe-geante.properties`.
2. Gardez seulement les clés à changer : une clé absente garde sa valeur par défaut.
3. Première ligne : `# Scénario : une phrase qui le décrit` (elle s'affiche dans la fenêtre de choix).
4. Ajoutez son nom à la liste `Scenarios.BUNDLED` (paquetage `settings`). Un test vérifie que la
   liste et les fichiers correspondent.

Une valeur hors plage empêche le démarrage, avec un message qui nomme la clé fautive.

## Les clés

Les valeurs par défaut viennent de `src/main/resources/simulation.properties` (seule source de vérité,
où chaque clé est aussi commentée).

| Clé | Défaut | Plage | Effet |
|-----|--------|-------|-------|
| `seed` | 42 | tout entier | Graine du hasard. Même graine = même ville et mêmes arrivées de clients. |
| `city.width` | 2274 | 800 – 4800 | Largeur de la ville (px). Plus grand = plus de nœuds. Ratio 3:2 conseillé. |
| `city.height` | 1516 | 600 – 3200 | Hauteur de la ville (px). |
| `city.intersectionSpacing` | 150 | 80 – 400 | Distance minimale entre intersections. Plus petit = ville plus dense. |
| `city.busLines` | 7 | 1 – 20 | Lignes de bus voulues (une petite ville peut en recevoir moins ; c'est affiché au démarrage). |
| `fleet.busesPerLine` | 2 | 1 – 10 | Bus par ligne, répartis régulièrement sur l'aller-retour. |
| `fleet.busCapacity` | 5 | 1 – 100 | Places par bus. Plein = FULL, il refuse les clients. |
| `fleet.ubers` | 5 | 0 – 100 | Nombre d'Uber (un client à la fois chacun). |
| `customers.perMinute` | 2 | 0 – 100 | Débit de nouveaux clients (par minute simulée) sur les ticks où des clients apparaissent. |
| `customers.spawnEveryTicks` | 3 | 1 – 600 | Les clients n'apparaissent qu'un tick sur N. **Débit réel = `perMinute` ÷ `spawnEveryTicks`** (défaut : ≈ 0,67/min). |
| `customers.rushHourFactor` | 10 | 1 – 50 | Multiplicateur du bouton « Heure de pointe ». |
| `customers.terminusShare` | 0.4 | 0 – 1 | Part des clients en bus qui vont à une **fin de ligne**. Personne n'apparaît à un terminus. |
| `customers.offNetworkShare` | 0.15 | 0 – 1 | Part des clients qui partent ou vont **hors réseau** : ils prennent un Uber pour tout le trajet. |
| `customers.transferMinutes` | 5 | 0 – 60 | Attente estimée à une correspondance, utilisée pour planifier les trajets. |
| `fares.bus` | 3.50 | 0 – 50 | Prix d'un trajet en bus (en $), correspondances incluses. |
| `fares.uberBase` | 3.00 | 0 – 50 | Course Uber : montant de base (en $). |
| `fares.uberPerMinute` | 0.60 | 0 – 10 | Course Uber : prix par minute simulée dans la voiture (en $). |
| `engine.ticksPerSecond` | 20 | 1 – 200 | Ticks par seconde en ×1 (1 tick = 6 secondes simulées). |

Changer une clé `city.*` ou `seed` régénère la carte au lancement suivant (quelques dixièmes de seconde).

## Les scénarios fournis et leurs questions de discussion

Laissez tourner chaque scénario au moins jusqu'à 16 h simulées (×16 aide), puis discutez en équipe.
Appuyez vos réponses sur des **chiffres** du tableau de bord.

| Scénario | Ce qui change | Questions de discussion |
|----------|---------------|-------------------------|
| `defaut` | La ville resserrée : bus de 5 places, 7 lignes, 5 Uber | Les files se stabilisent-elles ? Où se forment-elles : aux correspondances, aux arrêts isolés ? Pourquoi là ? |
| `gros-bus` | Bus de 40 places | Quelle est la capacité **minimale** qui stabilise la file jaune (essayez 5, 8, 12, 20) ? Que deviennent les recettes ? Un bus de 40 places à moitié vide est-il un bon investissement ? |
| `plus-de-bus` | 4 bus par ligne (5 places) | Même nombre total de places que des bus de 10 : qu'est-ce qui réduit le plus l'**attente** ? Pourquoi la fréquence compte-t-elle autant que la capacité ? |
| `sans-uber` | Aucun Uber, aucun client hors réseau | Qui perd le plus quand l'Uber disparaît ? Le prix moyen d'un trajet baisse : est-ce une bonne nouvelle pour tout le monde ? |
| `flotte-uber` | 5 Uber, 60 % de clients hors réseau | À partir de combien d'Uber la file verte arrête-t-elle de grossir ? Le seuil est-il proportionnel à la demande ? Pourquoi un Uber passe-t-il autant de temps « en route vers le client » ? |
| `correspondances-cheres` | Correspondance estimée à 30 min | Les clients évitent les correspondances : leurs trajets s'allongent-ils ? Les files se déplacent-elles vers d'autres arrêts ? Que dit ce scénario sur le *coût perçu* d'un trajet ? |
| `terminus-populaires` | 90 % des clients vont en bout de ligne | Les bus du retour vers le centre sont-ils vides ? Comment une vraie société de transport gérerait-elle ce déséquilibre ? |
| `ville-dense` | Intersections à 100 px | Combien de nœuds de plus ? Temps de chargement, rythme du moteur en ×16, durée des trajets : qu'est-ce qui change, et pourquoi ? |
| `grande-ville` | La grande ville d'origine : 2400 × 1600, 8 lignes, bus de 40 places | Plus de lignes et plus de places : la ville est-elle « bien desservie » ? Comment le mesureriez-vous ? |
| `stress-test` | Très grande ville, 14 lignes, 8 bus/ligne, 40 Uber, 40 clients/min | Le rythme du moteur tient-il en ×16 ? Quelle partie du code ralentit le plus (indice : combien de demandes chaque Uber trie-t-il) ? La file Uber grossit : la mémoire aussi ? |

## Les reponses
| Scénario | Réponses aux questions de discussion |
| :--- | :--- |
| **`defaut`** | **Stabilisation des files :** Oui, les files se stabilisent. À **18:33**, on compte seulement **38 clients en attente** (36 pour le bus et 2 pour l'Uber) pour **391 clients déjà arrivés** (sur 447 générés), ce qui montre que la flotte absorbe la demande.<br>**Localisation des files :** Les plus grosses files (pastilles de **4 à 7 clients**) se forment aux **arrêts de correspondance** (croisements de plusieurs lignes), car ils cumulent les nouveaux usagers et les passagers en transit, saturant rapidement les bus de **5 places**. |
| **`gros-bus`** | **Capacité minimale de stabilisation :** Dès **5 places** (`defaut`), la file jaune finit par se stabiliser (**36 clients** en attente de bus), mais avec une attente moyenne plus élevée (**27,0 min**) due aux refus de montée. En passant à **40 places**, aucun bus n'est jamais plein (`Bus FULL : 0`) et l'attente moyenne baisse légèrement à **24,3 min** (le temps d'attente résiduel est uniquement dû à la fréquence des bus, pas à leur taille). Un seuil intermédiaire autour de **8 à 12 places** suffit déjà à absorber les pics aux correspondances.<br>**Évolution des recettes :** Les recettes du bus plafonnent (**1 183,00 \$** pour 338 trajets à 16:59), car la demande totale de voyageurs n'augmente pas : une fois que tous les clients peuvent monter dès le premier passage, ajouter des places supplémentaires ne génère aucun billet en plus.<br>**Rentabilité :** Non, un bus de **40 places** est un mauvais investissement ici. Sur la carte, la grande majorité des bus transportent entre **0 et 5 passagers** (taux d'occupation inférieur à 15 %) : on paie les coûts d'achat, de carburant et d'entretien d'un grand autobus pour un volume de passagers qu'un minibus de 10–12 places assurerait tout aussi bien. |
| **`plus-de-bus`** | **Ce qui réduit le plus l'attente :** Doubler la fréquence (**4 bus par ligne de 5 places**) réduit beaucoup plus l'attente que d'augmenter la capacité. L'**attente moyenne chute à 13,3 min** (contre **27,0 min** en `defaut` et **24,3 min** en `gros-bus` avec des bus de 40 places), et le trajet porte-à-porte tombe à **65,6 min** (contre 87,9 min en `gros-bus`). De plus, le nombre de clients en attente de bus descend à **15** (17 au total moins 2 en attente Uber) et aucun bus n'est plein (`Bus FULL : 0`).<br>**Pourquoi la fréquence compte autant que la capacité :** Avec des bus peu fréquents, même gigantesques (`gros-bus`), un client qui manque un bus subit tout l'intervalle entre deux passages, et cet intervalle s'additionne à chaque correspondance. Doubler le nombre de bus divise le temps entre deux passages par deux, ce qui réduit mécaniquement l'attente à chaque arrêt tout en évitant que les files aient le temps de grossir au-delà de 5 personnes. |
| **`sans-uber`** | **Qui perd le plus quand l'Uber disparaît :** Ce sont d'abord les **habitants des zones hors réseau** qui perdent toute possibilité de se déplacer (la part de trajets hors réseau étant mise à zéro). Ensuite, ce sont les **usagers habituels du bus** : le report des voyageurs sur les lignes de bus de **5 places** (408 trajets bus effectués contre 367 en `defaut`) sature les arrêts de correspondance (jusqu'à **14 clients en attente** sur un seul nœud central, **47 clients en attente** au total) et fait grimper l'attente moyenne à **30,0 min** (contre 27,0 min en `defaut`).<br>**La baisse du prix moyen est-elle une bonne nouvelle pour tout le monde :** Le prix moyen d'un trajet chute à **3,50 \$** (contre **5,96 \$** en `defaut`), ce qui profite aux voyageurs à petit budget. Toutefois, ce n'est pas une bonne nouvelle pour tous : les usagers subissent des trajets porte-à-porte nettement plus longs (**106,6 min** en moyenne contre **92,4 min** en `defaut`), des bus bondés et des correspondances forcées, tandis que les quartiers sans arrêt de bus sont complètement enclavés. |
| **`night-time`** *(scénario équipe)* | **Absorption de la demande par la flotte Uber :** Les **12 Uber** absorbent très efficacement la demande réduite (0,25 client/min, dont **75 %** hors réseau) en réalisant **109 courses** contre seulement **26 trajets en bus** à **16:34** (tick 6342). On ne compte que **10 clients en attente** au total (7 pour le bus et 3 dans la file d'attente Uber) pour **132 clients arrivés** (sur 146 générés). Aucun bus n'est plein (`Bus FULL : 0`) grâce à la capacité de **20 places**.<br>**Impact sur les temps et les coûts :** L'**attente moyenne** reste élevée (**30,7 min**) car les usagers des **4 lignes de bus** n'ont qu'**1 bus par ligne** (intervalle très long entre deux passages), mais le **trajet porte-à-porte** chute à **59,5 min** (contre **92,4 min** en `defaut`) car les trajets en Uber sont directs et sans correspondance. En revanche, le **prix moyen d'un trajet** explose à **22,32 \$** (contre **5,96 \$** en `defaut`), porté par la forte part d'Uber (26,30 \$ en moyenne par course) et la tarification majorée de nuit (**4,50 \$ + 0,85 \$/min**). |


## Les limites de ce modèle

Un modèle simplifie toujours. Ces simplifications sont **voulues**, mais elles limitent ce qu'on peut
conclure. Pour chacune : qu'est-ce qu'elle cache ? Comment la lever ?

| Simplification | Ce qu'elle cache | Amélioration possible |
|----------------|------------------|-----------------------|
| Tous les véhicules roulent à la même vitesse (1 tronçon = 1 minute), sans circulation. | Les bouchons, les heures de pointe sur la route, l'avantage des voies réservées aux bus. | Une vitesse par tronçon, qui baisse avec le nombre de véhicules. |
| Pas de marche à pied. | Un client à 2 minutes d'un arrêt prend un Uber pour tout son trajet. | Une marche jusqu'à l'arrêt le plus proche, avec une vitesse de marche. |
| Le client choisit son trajet une fois, à l'apparition, et ne change jamais d'avis. | Un client bloqué derrière des bus pleins devrait pouvoir changer de ligne ou prendre un Uber. | Recalculer le trajet sur des événements (bus FULL passé, attente trop longue). |
| Le mode (bus ou Uber) est imposé par l'endroit où le client part et arrive. | Personne ne choisit l'Uber parce qu'il est pressé, ni le bus parce qu'il est moins cher. | Un coût généralisé : prix + valeur du temps × durée, avec des profils de clients. |
| Les bus suivent un horaire implicite (aller-retour sans fin), sans régulation. | Les bus d'une ligne finissent par se suivre en paquet (*bus bunching*). | Des départs à intervalles fixes, ou un bus qui attend s'il est trop près du précédent. |
| Un Uber prend le client le plus proche, chacun pour soi. | Une attribution globale peut faire beaucoup mieux (et le client le plus ancien peut attendre longtemps). | Un dispatcher central (question Q12) ou une file « premier arrivé, premier servi » (Q6). |
| La demande est uniforme dans la journée et dans la ville. | Les quartiers résidentiels, les centres d'emploi, les heures de pointe réelles. | Des zones de demande et un débit qui varie selon l'heure simulée. |
| Les tarifs sont fixes. | La tarification dynamique, les abonnements, les correspondances payantes. | Un tarif Uber qui monte quand la file est longue. |

## Fiche d'expérience (à recopier)


| Scénario | Heure simulée | En attente (bus / Uber) | Bus FULL | Attente moyenne | Trajet porte-à-porte | Prix moyen d'un trajet | Rythme du moteur en ×16 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `defaut` | J1 18:33 | 36 / 2 | 0 | 27,0 min | 92,4 min | 5,96 $ | ~320 ticks/s  |
| `gros-bus` | J1 16:59 | 38 / 2 | 0 | 24,3 min | 87,9 min | 6,33 $ | ~320 ticks/s  |
| `plus-de-bus` | J1 17:06 | 15 / 2 | 0 | 13,3 min | 65,6 min | 6,32 $ | ~320 ticks/s  |
| `sans-uber` | J1 17:50 | 47 / 0 | 0 | 30,0 min | 106,6 min | 3,50 $ | ~320 ticks/s  |
| `night-time` | J1 16:34 | 7 / 3 | 0 | 30,7 min | 59,5 min | 22,32 $ | ~320 ticks/s  |
