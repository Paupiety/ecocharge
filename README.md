# EcoCharge - Architecture Clean en Java

## Vue d'ensemble

**EcoCharge** est une application de gestion de sessions de recharge de véhicules électriques, implémentée suivant les principes de la **Clean Architecture** en Java, sans dépendance à des frameworks externes.

### Fonctionnalités
- Démarrer/arrêter des sessions de recharge
- Gérer l'état des bornes de recharge (disponible, occupée, en panne)
- Calculer le prix en fonction de l'heure (heure creuse vs pleine)
- Notifier les utilisateurs des changements d'état

### Objectifs techniques
- Respecter les principes de la Clean Architecture
- Inverser les dépendances (Dependency Inversion Principle)
- Séparer les responsabilités (Single Responsibility)
- Faciliter les tests et la maintenabilité

## L'architecture

### Qu'est-ce que la Clean Architecture ?

La **Clean Architecture** est une approche de conception logicielle qui organise le code en **couches concentriques** indépendantes. Chaque couche a des responsabilités claires et ne dépend que des couches internes.

```
┌─────────────────────────────────────┐
│   INFRASTRUCTURE                 │
│  (Frameworks, BD, APIs externes)    │
│  ├── Adapters (Repositories)        │
│  └── Implementations concrètes      │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│   APPLICATION                    │
│  (Use Cases, Ports, DTOs)           │
│  ├── Use Cases                      │
│  ├── Ports (Interfaces)             │
│  └── DTOs (requêtes/réponses)       │
└─────────────────────────────────────┘
              ↓
┌─────────────────────────────────────┐
│   DOMAIN                         │
│  (Métier pur - 0 dépendances)       │
│  ├── Entities                       │
│  ├── Enums                          │
│  └── Services métier                │
└─────────────────────────────────────┘
```

## Structure du projet

```
ecocharge_clean_archi/
│
├── src/main/java/org/example/
│   │
│   ├── domain/
│   │   ├── entity/
│   │   │   ├── Session.java
│   │   │   ├── Station.java
│   │   │   └── User.java
│   │   ├── enums/
│   │   │   ├── StationState.java
│   │   │   ├── StationException.java
│   │   │   └── SessionException.java
│   │   └── service/
│   │       └── PricingService.java
│   │
│   ├── application/
│   │   ├── port/
│   │   │   ├── StationRepository.java
│   │   │   ├── SessionRepository.java
│   │   │   ├── NotificationPort.java
│   │   │   └── CharginSessionUseCase.java
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   │   └── StartSessionRequest.java
│   │   │   └── response/
│   │   │       └── StartSessionResult.java
│   │   └── [Use Cases]
│   │       ├── ChargingSessionUseCase.java
│   │       └── StopChargingSessionUseCase.java
│   │
│   └── infrastructure/
│       └── adapter/
│           ├── persistence/
│           │   ├── StationRepositoryImpl.java
│           │   └── SessionRepositoryImpl.java
│           └── notification/
│               └── NotificationImpl.java
│
└── src/test/java/org/example/
    └── application/
        └── ChargingSessionTest.java

```
## Résumé de l'architecture

| Aspect | Décision                   | Raison                               |
|--------|----------------------------|--------------------------------------|
| **Ports** | Interfaces abstraites      | Inversion des dépendances            |
| **DTOs** | Records (immuables)        | Transfert de données typé            |
| **Enums** | États et exceptions        | Centralisation                       |
| **Services** | Logique métier pure        | Testabilité et réutilisabilité       |
| **Repositories** | Implémentations en mémoire | Simulation sans dépendances externes |
| **Notifications** | Console                    | Visibilité des événements            |
| **Tests** | Main avec descriptions     | Démonstration des cas d'usage        |

## Tests

## Compiler et exécuter les tests

**Windows (Batch)** :
```batch
run_tests.bat
```

**Linux/Mac (Shell)** :
```bash
./run_tests.sh
```

**Manuellement** :
```bash
# Compiler
javac -d target/classes -encoding UTF-8 src/main/java/**/*.java src/test/java/**/*.java

# Exécuter
java -cp target/classes org.example.application.ChargingSessionTest
```