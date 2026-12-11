# RSA Escape Room

Et singleplayer-spil med fem RSA-udfordringer. Java står for beregningerne, og Javalin serverer brugergrænsefladen og API'et på samme adresse.

## Start spillet

1. Klon projektet, og åbn mappen med `pom.xml` i IntelliJ IDEA som et Maven-projekt.
2. Vælg JDK 21, og kør `app.Main`.
3. Åbn [localhost:7070](http://localhost:7070/) i din browser.

Hvis du har Maven og JDK 21 installeret, kan du også starte spillet fra projektmappen.

```sh
mvn compile exec:java "-Dexec.mainClass=app.Main"
```

Brugergrænsefladen ligger i `src/main/resources/public` og indlæses direkte af Java-serveren. Projektet kræver kun en moderne browser til at vise spillet.
