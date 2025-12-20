package sk.tuke.kpi.oop.game.scenarios.level;

import sk.tuke.kpi.gamelib.actions.ActionSequence;
import sk.tuke.kpi.gamelib.actions.Invoke;
import sk.tuke.kpi.gamelib.actions.Wait;
import java.util.ArrayList;
import java.util.List;

public class PuzzleManager {

    private final int[] correctSequence;
    private final List<Integer> pressedSequence = new ArrayList<>();
    private final PuzzleButton[] buttons;
    private final PuzzleLight[] lights;
    private final PuzzleDoor door;
    private boolean solved = false;

    public PuzzleManager(int[] correctSequence, PuzzleButton[] buttons, PuzzleLight[] lights, PuzzleDoor door) {
        this.correctSequence = correctSequence;
        this.buttons = buttons;
        this.lights = lights;
        this.door = door;

        for (PuzzleButton button : buttons) {
            button.setManager(this);
        }

        startHintSequence();
    }

    private void startHintSequence() {
        if (solved) return;

        new ActionSequence<>(
            new Invoke<>(() -> lights[correctSequence[0] - 1].turnOn()),
            new Wait<>(1f),
            new Invoke<>(() -> lights[correctSequence[0] - 1].turnOff()),
            new Invoke<>(() -> lights[correctSequence[1] - 1].turnOn()),
            new Wait<>(1f),
            new Invoke<>(() -> lights[correctSequence[1] - 1].turnOff()),
            new Invoke<>(() -> lights[correctSequence[2] - 1].turnOn()),
            new Wait<>(1f),
            new Invoke<>(() -> lights[correctSequence[2] - 1].turnOff()),
            new Wait<>(3f),
            new Invoke<>(this::startHintSequence)
        ).scheduleFor(lights[0]);
    }

    public void buttonPressed(int buttonId) {
        if (solved) return;

        pressedSequence.add(buttonId);

        if (pressedSequence.size() == correctSequence.length) {
            checkSequence();
        }
    }

    private void checkSequence() {
        boolean correct = true;
        for (int i = 0; i < correctSequence.length; i++) {
            if (pressedSequence.get(i) != correctSequence[i]) {
                correct = false;
                break;
            }
        }

        if (correct) {
            solved = true;
            for (PuzzleLight light : lights) {
                light.turnOn();
            }
            door.unlock();
        } else {
            resetPuzzle();
        }
    }

    private void resetPuzzle() {
        pressedSequence.clear();
        for (PuzzleButton button : buttons) {
            button.reset();
        }
    }
}
