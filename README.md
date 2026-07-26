# PasswordCracker v1 — Patron Simple Factory

Outil en ligne de commande permettant de retrouver un mot de passe à partir de son hash MD5, en utilisant deux stratégies interchangeables (dictionnaire et force brute) créées via une fabrique simple.

## 1. Introduction

Ce projet est réalisé dans le cadre du Mini-Projet 1 du module de conception logicielle. L'objectif est de développer une première version d'un outil de cassage de mot de passe, `passwordCracker`, en appliquant le patron de création **Simple Factory**.

## 2. Présentation du problème

Les mots de passe sont généralement stockés sous forme de hash plutôt qu'en clair. Lors d'un audit de sécurité, il est utile de pouvoir vérifier la robustesse d'un mot de passe en tentant de le retrouver à partir de son empreinte MD5. Deux approches classiques existent :

- **Dictionnaire** : tester une liste de mots connus.
- **Force brute** : générer et tester toutes les combinaisons possibles jusqu'à une longueur donnée.

Le programme doit permettre de choisir la stratégie à l'exécution, sans jamais instancier directement les classes concrètes dans le point d'entrée.

## 3. Architecture

L'architecture repose sur quatre classes principales, plus une classe utilitaire :

| Classe | Rôle |
|---|---|
| `HashCracker` | Interface commune définissant la méthode `crack(hash)` |
| `DictionaryHashCracker` | Stratégie concrète : recherche dans un fichier dictionnaire |
| `BruteForceHashCracker` | Stratégie concrète : génération exhaustive de combinaisons (a-z, longueur ≤ 4) |
| `HashCrackerFactory` | Fabrique simple centralisant la création des stratégies |
| `MD5Utils` | Classe utilitaire partagée pour le calcul du hash MD5 (évite la duplication de code) |
| `Main` | Point d'entrée : parsing des arguments `-m` et `-h`, affichage du résultat |

Le programme principal ne connaît que l'interface `HashCracker` et la fabrique — jamais les classes concrètes directement, conformément à la contrainte imposée.

## 4. Diagramme UML

```
        <<interface>> HashCracker
              crack(hash): String
                 ▲            ▲
          implements      implements
                 │            │
DictionaryHashCracker   BruteForceHashCracker
      crack(hash)             crack(hash)
                 ▲            ▲
             crée │            │ crée
                  └─────┬──────┘
                        │
              HashCrackerFactory
           create(method): HashCracker
```

*(voir aussi le diagramme fourni séparément en image)*

## 5. Usage du patron Simple Factory

La classe `HashCrackerFactory` expose une méthode statique `create(String method)` qui retourne une instance de `HashCracker` selon la méthode demandée (`"BRUTE"` ou `"DICO"`) :

```java
HashCracker cracker = HashCrackerFactory.create("DICO");
String result = cracker.crack(hash);
```

Le client (`Main`) manipule uniquement le type `HashCracker` : il ne connaît ni `DictionaryHashCracker` ni `BruteForceHashCracker`. Ceci respecte la contrainte « les classes concrètes ne doivent pas être instanciées directement dans le programme principal » et centralise toute la logique de création dans la fabrique.

## 6. Résultats obtenus

Compilation :

```bash
javac -encoding UTF-8 -d out src/main/java/passwordcracker/*.java
```

Exécution — cassage par dictionnaire (hash MD5 de « test ») :

```
$ java -cp out passwordcracker.Main -m DICO -h 098f6bcd4621d373cade4e832627b4f6
Méthode utilisée : DICO
Password found: test
Temps d'exécution : 52 ms
Nombre de tentatives : 6
```

Exécution — cassage par force brute (même hash) :

```
$ java -cp out passwordcracker.Main -m BRUTE -h 098f6bcd4621d373cade4e832627b4f6
Méthode utilisée : BRUTE
Password found: test
Temps d'exécution : 3603 ms
Nombre de tentatives : 355414
```

Cas où le mot de passe n'est pas trouvé (mot absent du dictionnaire et de longueur > 4) :

```
$ java -cp out passwordcracker.Main -m DICO -h 5f4dcc3b5aa765d61d8327deb882cf99
Méthode utilisée : DICO
Password not found
```

*Vidéo de présentation : (https://youtu.be/tHf1HPgxNHA)*

## 8. Conclusion

Ce mini-projet a permis de mettre en pratique le patron Simple Factory pour centraliser la création d'objets et découpler le programme principal des implémentations concrètes des stratégies de cassage. La limite principale de cette approche — la nécessité de modifier `HashCrackerFactory` pour ajouter une nouvelle stratégie — sera adressée dans le mini-projet suivant.

## Questions de réflexion

**1. Quels avantages apporte la fabrique simple ?**
Elle centralise la logique de création des objets, masque les détails d'instanciation au code client, et découple le programme principal des classes concrètes. Le client dépend uniquement de l'interface `HashCracker`.

**2. Quels sont ses inconvénients ?**
La fabrique doit être modifiée à chaque ajout d'une nouvelle stratégie (violation du principe Open/Closed). Elle centralise aussi toute la logique de choix dans une seule classe, qui peut grossir avec le nombre de stratégies.

**3. Que faut-il modifier lorsqu'une nouvelle stratégie est ajoutée ?**
Il faut créer la nouvelle classe implémentant `HashCracker`, puis modifier le `switch` (ou `if/else`) de `HashCrackerFactory.create()` pour y ajouter le nouveau cas.

**4. La fabrique respecte-t-elle le principe Open/Closed ?**
Non. Ajouter une stratégie nécessite de modifier le code existant de `HashCrackerFactory` plutôt que de simplement l'étendre. C'est précisément cette limite qui sera corrigée dans le mini-projet suivant (probablement via une Factory Method ou une fabrique enregistrable dynamiquement).

## Structure du dépôt

```
PasswordCracker/
├── README.md
├── dictionaries/
│   └── dictionary.txt
└── src/main/java/passwordcracker/
    ├── HashCracker.java
    ├── DictionaryHashCracker.java
    ├── BruteForceHashCracker.java
    ├── HashCrackerFactory.java
    ├── MD5Utils.java
    └── Main.java
```

## Compilation et exécution

```bash
javac -encoding UTF-8 -d out src/main/java/passwordcracker/*.java
java -cp out passwordcracker.Main -m BRUTE -h <hash_md5>
java -cp out passwordcracker.Main -m DICO  -h <hash_md5>
```
