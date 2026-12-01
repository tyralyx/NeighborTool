#NeighborTool fix

Extract this ZIP into the root of your EXISTING neighbortool project (the folder containing pom.xml), allowing it to replace:
- pom.xml
- src/main/java/com/dailylife/neighbortool/controller/NeighborToolController.java

Then stop Spring Boot (Ctrl+C), and run:
  mvn clean spring-boot:run

Keep PostgreSQL running with:
  docker compose up -d

Open:
  http://localhost:8080/

The explicit @PathVariable names fix the runtime error about String argument names. The Maven compiler parameters setting also preserves parameter names in compiled classes.
