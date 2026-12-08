# CMPT276F26_Group2

## Build and Run

Make sure Java 25 or later and Maven are installed before running the game.

Open a terminal and navigate to the `aiactivist` folder, where `pom.xml` is located.

To build the project:

```bash
mvn clean package
```

To run the game:

```bash
mvn javafx:run
```

To run the game directly from the generated JAR:

```bash
java -jar target/aiactivist-1.0-SNAPSHOT.jar
```

The generated JAR is platform-specific and has been tested on Windows 11.


## Testing

We use JUnit 5 for unit and integration testing. All test files are located in `src/test/java/com/aiactivist/`.

To run all tests:

```bash
mvn test
```

To run a specific test class:

```bash
mvn -Dtest=MovingEnemyTest test
```

We use JaCoCo to measure line and branch coverage. To generate the coverage report:

```bash
mvn clean verify
```

The report can be found at `target/site/jacoco/index.html`. Open this file in a browser to view the results.

## Javadocs

To generate the API documentation:

```bash
mvn javadoc:javadoc
```

The documentation can be found at `target/reports/apidocs/index.html`. Open this file in a browser to view the documentation.