# Même graine, arrivées de clients différentes

**Trouvé par** : l'équipe, avec l'aide d'une IA (Claude) — **Corrigé par** : l'équipe — **Commit du test** : 5dbd741 — **Commit de la correction** : 39ab9fb (HEAD -> bug-meme-graine) Corrige : un Random par Uber, les arrivées de clients ne dépendent plus des threads

## Symptôme
`SIMULATION.md` promet : « Même graine = même ville et mêmes arrivées de clients ». Ce n'est pas le
cas : deux lancements du scénario par défaut (graine 42) ne font pas apparaître les mêmes clients.
Après quelques minutes simulées, le compteur « Arrivés » et les trajets des nouveaux clients
diffèrent d'un lancement à l'autre.

## Étapes pour reproduire
1. Scénario par défaut, vitesse ×1 (la vitesse ne change rien).
2. Créer deux `Simulation` avec les mêmes réglages et appeler `tick()` 600 fois sur chacune
   (une heure simulée), en notant `snapshot().stats().spawned()` après chaque tick.
3. Comparer les deux listes.

## Résultat attendu / obtenu
- **Attendu** : les deux listes sont identiques.
- **Obtenu** : elles divergent à chaque fois. Sur 5 paires d'exécutions, la première différence
  est arrivée aux ticks 12, 42, 117, 123 et 171 (par exemple 3 clients apparus contre 2).

## Recherche
- En comparant deux exécutions, un même numéro de client n'avait pas le même trajet
  (client 120 : ligne 63 dans une exécution, ligne 25 dans l'autre). Le problème est donc dans
  **la création des clients**, pas dans leur déplacement.
- `CustomerSpawner` tire tous ses nombres au hasard dans le `Random` reçu de `Simulation`.
  En cherchant qui d'autre reçoit ce même objet, on trouve les Uber : `Simulation` passe le même
  `random` à chaque `new Uber(...)`.
- `Uber.wanderToRandomNeighbor()` appelle `random.nextInt(...)` pendant `update()`, et les Uber
  sont mis à jour **en parallèle** (`ubers.parallelStream()`, phase 2 du tick).
- Hypothèse écartée : les courses entre threads pour monter dans un bus (`Bus.tryBoard`) changent
  qui monte, mais pas qui apparaît. Elles n'expliquent pas un nombre de clients différent.

## Cause
Un seul `java.util.Random` est partagé entre le générateur de clients (`CustomerSpawner`, phase 4,
thread du moteur) et tous les Uber (phase 2, plusieurs threads). Un `Random` donne une suite de
nombres fixée par la graine, mais **chaque tirage consomme le nombre suivant**. Quand les Uber tirent
en parallèle, l'ordre de leurs tirages dépend des threads, donc chaque Uber choisit un voisin
différent d'une exécution à l'autre. Les Uber ne suivent plus les mêmes routes, ne tirent plus le
même nombre de fois, et le générateur de clients reçoit des nombres différents.

## Correction
Dans `Simulation`, chaque Uber reçoit son **propre** générateur, dérivé de la graine :
`new Random(settings.seed() + i)`. Le `Random` partagé ne sert plus qu'au générateur de clients et
au placement de départ des Uber, deux étapes faites sur le thread du moteur, toujours dans le même
ordre. Chaque Uber ne tire que dans son propre générateur et toujours depuis un seul thread à la
fois : ses tirages ne dépendent plus de l'ordre des threads.

Limite : les courses voulues par le projet (`Bus.tryBoard`, et `Customer.tryClaim` en mode FIFO)
peuvent toujours changer **qui** monte en premier. La promesse de `SIMULATION.md` porte sur la ville
et les arrivées de clients, et celles-ci sont maintenant identiques.

## Test de non-régression
`SimulationTest.sameSeedGivesTheSameCustomerArrivals` : lance deux simulations d'une heure avec les
mêmes réglages et vérifie que le nombre de clients apparus est le même après chaque tick, sur trois
paires d'exécutions. Il échouait 3 fois sur 3 avant la correction, et passe maintenant.