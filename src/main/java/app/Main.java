package app;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class Main {
    static Controller controller = new Controller();
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
            config.routes.post("/game", controller::handleStart);
            config.routes.post("/game/level2", controller::handleGeneratePublicKey);
            config.routes.post("/game/level3", controller::handleGeneratePrivateKey);
            config.routes.post("/game/level4", controller::handlePlayerGetsEncryptedMsg);
            config.routes.post("/game/level4/decrypt", controller::handleDecryptMessage);
            config.routes.post("/game/victory", controller::handleVictory);


        });
        app.start(7070);






    }
}
