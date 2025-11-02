Smart Scheduling — SCC / Topological Ordering / Shortest & Longest Paths in a DAG
About the Project

This project implements:

Strongly Connected Components (Tarjan’s Algorithm)

Graph condensation into a Directed Acyclic Graph (DAG)

Topological sorting (Kahn’s Algorithm)

Single-source shortest paths in a DAG

Longest path (critical path) in a DAG using dynamic programming

Weight model: edge weights.
This choice is justified because the JSON dataset contains the field w, and most scheduling-related tasks represent durations on edges.



Build and Run (IntelliJ + Maven)

Clone the repository or extract the smart-scheduling folder.

Open IntelliJ IDEA → File → Open... and select the root directory smart-scheduling.

Wait for IntelliJ to download project dependencies (Jackson, JUnit).

To run:

Execute the app.App class (Right-click → Run 'App.main()') with a JSON path argument, for example:


Run/Edit Configurations → Program arguments: data/tasks (1).json


Or from the terminal:
mvn package
java -jar target/smart-scheduling-1.0-SNAPSHOT.jar "data/tasks (1).json"

Run via IntelliJ or:
mvn test


Program Output

The program prints:

List of SCCs and their sizes

Condensed graph edges between components

Topological ordering of components

Execution order of original tasks after SCC condensation

Shortest distances from the source component

Longest (critical) path from the source component + path reconstruction:
