package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.Scene;
import sk.tuke.kpi.oop.game.characters.Ripley;
import sk.tuke.kpi.oop.game.characters.Alien;
import sk.tuke.kpi.oop.game.items.Hammer;
import sk.tuke.kpi.oop.game.items.Collectible;

public class MissionManager {

    private enum MissionStep {
        LOOT_LOCKERS,
        CLEAR_ENEMIES,
        PICKUP_HAMMER,
        REPAIR_COMPUTER,
        OPEN_DOOR,
        PICKUP_MINES,
        DESTROY_EGGS,
        CLEAR_SPAWNED_ENEMIES,
        SOLVE_PUZZLE,
        COMPLETE
    }

    private MissionStep currentStep = MissionStep.LOOT_LOCKERS;
    private int lockersLooted = 0;

    public void update(Scene scene) {
        Ripley ripley = scene.getFirstActorByType(Ripley.class);
        if (ripley == null) return;

        switch (currentStep) {
            case LOOT_LOCKERS:
                if (lockersLooted >= 3) {
                    currentStep = MissionStep.CLEAR_ENEMIES;
                }
                break;

            case CLEAR_ENEMIES:
                int alienCount = countAliens(scene);
                if (alienCount == 0) {
                    currentStep = MissionStep.PICKUP_HAMMER;
                }
                break;

            case PICKUP_HAMMER:
                if (hasHammer(ripley)) {
                    currentStep = MissionStep.REPAIR_COMPUTER;
                }
                break;

            case REPAIR_COMPUTER:
                Computer computer = scene.getFirstActorByType(Computer.class);
                if (computer != null && computer.isRepaired()) {
                    currentStep = MissionStep.OPEN_DOOR;
                }
                break;

            case OPEN_DOOR:
                Computer comp = scene.getFirstActorByType(Computer.class);
                if (comp != null && comp.isDoorOpened()) {
                    currentStep = MissionStep.PICKUP_MINES;
                }
                break;

            case PICKUP_MINES:
                if (hasMines(ripley)) {
                    currentStep = MissionStep.DESTROY_EGGS;
                }
                break;

            case DESTROY_EGGS:
                if (countEggs(scene) == 0) {
                    currentStep = MissionStep.CLEAR_SPAWNED_ENEMIES;
                }
                break;

            case CLEAR_SPAWNED_ENEMIES:
                int spawnedAliens = countAliens(scene);
                if (spawnedAliens == 0) {
                    currentStep = MissionStep.SOLVE_PUZZLE;
                }
                break;

            case SOLVE_PUZZLE:
                PuzzleDoor puzzleDoor = scene.getFirstActorByType(PuzzleDoor.class);
                if (puzzleDoor != null && puzzleDoor.isUnlocked()) {
                    currentStep = MissionStep.COMPLETE;
                }
                break;

            case COMPLETE:
                break;
        }
    }

    public void lockerLooted() {
        lockersLooted++;
    }

    public void drawObjective(Scene scene) {
        int y = scene.getGame().getWindowSetup().getHeight() - 20;
        String objective = "";

        switch (currentStep) {
            case LOOT_LOCKERS:
                objective = "OBJECTIVE: Loot all lockers to get supplies (" + lockersLooted + "/3)";
                break;
            case CLEAR_ENEMIES:
                objective = "OBJECTIVE: Clear the area of all aliens";
                break;
            case PICKUP_HAMMER:
                objective = "OBJECTIVE: Pick up the hammer from dead SpitterAlien (press ENTER)";
                break;
            case REPAIR_COMPUTER:
                objective = "OBJECTIVE: Use hammer to repair the computer (press U near computer)";
                break;
            case OPEN_DOOR:
                objective = "OBJECTIVE: Press U near computer to open the door";
                break;
            case PICKUP_MINES:
                objective = "OBJECTIVE: Pick up the mines (press ENTER)";
                break;
            case DESTROY_EGGS:
                objective = "OBJECTIVE: Place mines near eggs (BACKSPACE) and detonate (U near mine)";
                break;
            case CLEAR_SPAWNED_ENEMIES:
                objective = "OBJECTIVE: Clear all spawned aliens";
                break;
            case SOLVE_PUZZLE:
                objective = "OBJECTIVE: Solve the puzzle by pressing buttons in correct order";
                break;
            case COMPLETE:
                int w = scene.getGame().getWindowSetup().getWidth();
                int h = scene.getGame().getWindowSetup().getHeight();
                scene.getGame().getOverlay().drawText("MISSION COMPLETE!", w / 2 - 100, h / 2);
                return;
        }

        scene.getGame().getOverlay().drawText(objective, 10, y);
    }

    private boolean hasHammer(Ripley ripley) {
        int capacity = ripley.getBackpack().getCapacity();
        for (int i = 0; i < capacity; i++) {
            Collectible item = ripley.getBackpack().peek();
            if (item instanceof Hammer) {
                return true;
            }
            if (item != null) {
                ripley.getBackpack().shift();
            }
        }
        return false;
    }

    private boolean hasMines(Ripley ripley) {
        int capacity = ripley.getBackpack().getCapacity();
        for (int i = 0; i < capacity; i++) {
            Collectible item = ripley.getBackpack().peek();
            if (item instanceof Mine) {
                return true;
            }
            if (item != null) {
                ripley.getBackpack().shift();
            }
        }
        return false;
    }

    private int countAliens(Scene scene) {
        int count = 0;
        for (sk.tuke.kpi.gamelib.Actor actor : scene.getActors()) {
            if (actor instanceof Alien) {
                Alien alien = (Alien) actor;
                if (alien.getHealth().getValue() > 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countEggs(Scene scene) {
        int count = 0;
        for (sk.tuke.kpi.gamelib.Actor actor : scene.getActors()) {
            if (actor instanceof AlienEgg && !((AlienEgg) actor).isDestroyed()) {
                count++;
            }
        }
        return count;
    }
}
