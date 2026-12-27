
# AI Activist

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-007396?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-25A162?style=flat-square&logo=junit5&logoColor=white)
![JaCoCo](https://img.shields.io/badge/Coverage-JaCoCo-green?style=flat-square)
[![Java Build and Test](https://github.com/avipreet21/AI-Activist/actions/workflows/build.yml/badge.svg?branch=development)](https://github.com/avipreet21/AI-Activist/actions/workflows/build.yml)

## Overview

AI Activist is a privacy-themed 2D strategy game that explores the growing concerns surrounding artificial intelligence, corporate surveillance, and personal data privacy.

Players take on the role of an activist navigating a grid-based environment, collecting rewards, avoiding corporate CEOs, and overcoming obstacles. The game combines strategic decision-making with algorithm-driven enemy behaviour.

Originally developed as a team project for CMPT 276 (Introduction to Software Engineering) at Simon Fraser University, the project is being further developed independently as AI Activist 2.0.

## Gameplay

- Navigate a grid-based game environment.
- Collect regular and bonus rewards.
- Avoid moving enemies representing corporate CEOs.
- Survive punishments and environmental challenges.
- Make strategic decisions while enemies dynamically pursue the player.

## Gameplay Demonstration

![AI Activist Gameplay](Designs/Mockup.png)

## Technical Features

- Object-oriented software design
- Breadth-first search (BFS) enemy pathfinding
- JavaFX graphical user interface
- Model-View-Controller (MVC) architecture
- Grid-based collision detection
- Game state management
- Keyboard event handling
- Unit and integration testing
- Code coverage analysis using JaCoCo

## System Architecture

```mermaid
flowchart TD
    A[Application] --> B[Game Controller]
    B --> C[Game View]
    B --> D[Game Model]
    D --> E[Board and Cells]
    D --> F[Characters]
    D --> G[Rewards and Punishments]
    F --> H[Main Character]
    F --> I[Moving Enemies]
    I --> J[BFS Pathfinding]
```

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| User Interface | JavaFX |
| Build System | Apache Maven |
| Testing | JUnit 5, Mockito |
| Code Coverage | JaCoCo |
| Version Control | Git and GitHub |
| Pathfinding | Breadth-First Search |

## Getting Started

### Prerequisites

- Compatible Java Development Kit (JDK)
- Apache Maven

The original version requires Java 25 or later. Java 21 compatibility is being developed on the development branch.

### Clone the Repository

```bash
git clone https://github.com/avipreet21/AI-Activist.git
cd AI-Activist/aiactivist
```

### Build the Application

```bash
mvn clean package
```

### Run the Game

```bash
mvn javafx:run
```

Alternatively, run the generated platform-specific JAR:

```bash
java -jar target/aiactivist-1.0-SNAPSHOT.jar
```

## Software Testing

The project uses JUnit 5 for automated unit and integration testing.

Test coverage includes:

- Character movement
- Board functionality
- Enemy behaviour
- Reward collection
- Game controller
- Position calculations
- Game integration

Run all tests:

```bash
mvn test
```

Generate a JaCoCo coverage report:

```bash
mvn clean verify
```

The coverage report is available at:

```
target/site/jacoco/index.html
```

## My Contributions

As a member of the original development team, I contributed to the development, testing, debugging, and technical presentation of the game.

I am now working on extending the application independently, focusing on software maintainability, algorithmic improvements, and new gameplay features.

## AI Activist 2.0 Roadmap

- [ ] Improve enemy pathfinding using A*
- [ ] Introduce configurable enemy behaviours
- [ ] Add multiple difficulty levels
- [ ] Introduce privacy and surveillance mechanics
- [ ] Improve graphical user interface
- [ ] Implement automated CI/CD with GitHub Actions
- [ ] Create cross-platform desktop releases

## Development Workflow

| Branch | Purpose |
|---|---|
| main | Stable version |
| development | AI Activist 2.0 development |

## Credits

Originally developed as a collaborative software engineering project by Group 2 in CMPT 276 at Simon Fraser University.

The original team's contributions are preserved in the Git commit history.

## Project Motivation

AI Activist aims to encourage awareness of personal data privacy and the ethical challenges associated with artificial intelligence through interactive gameplay.

Your data is valuable. Your privacy is worth fighting for.
