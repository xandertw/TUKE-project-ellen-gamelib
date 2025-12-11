package sk.tuke.kpi.oop.game;

import sk.tuke.kpi.gamelib.Game;
import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.gamelib.GameApplication;
import sk.tuke.kpi.gamelib.World;
import sk.tuke.kpi.gamelib.Input;
import sk.tuke.kpi.gamelib.backends.lwjgl.LwjglBackend;
import sk.tuke.kpi.oop.game.scenarios.EscapeRoom;

public class Main {
    public static void main(String[] args) {
        Game game = new GameApplication(new LwjglBackend());

        Scene escapeRoom = new World(
            "escape-room",
            "maps/escape-room.tmx",
            new EscapeRoom.Factory()
        );

        escapeRoom.addListener(new EscapeRoom());

        game.addScene(escapeRoom);

        game.getInput().onKeyPressed(Input.Key.ESCAPE, game::stop);

        game.start();
    }
}
