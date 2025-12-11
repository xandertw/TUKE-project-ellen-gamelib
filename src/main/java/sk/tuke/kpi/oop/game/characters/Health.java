package sk.tuke.kpi.oop.game.characters;

import java.util.ArrayList;
import java.util.List;

public class Health {

    private int value;
    private final int maxValue;
    private final List<FatigueEffect> effects;

    @FunctionalInterface
    public interface FatigueEffect {
        void apply();
    }

    public Health(int initialValue, int maxValue) {
        this.value = initialValue;
        this.maxValue = maxValue;
        this.effects = new ArrayList<>();
    }

    public Health(int value) {
        this(value, value);
    }

    public int getValue() {
        return value;
    }

    public void refill(int amount) {
        value = Math.min(value + amount, maxValue);
    }

    public void restore() {
        value = maxValue;
    }

    public void drain(int amount) {
        int oldValue = value;
        value = Math.max(value - amount, 0);

        if (oldValue > 0 && value == 0) {
            for (FatigueEffect effect : effects) {
                effect.apply();
            }
        }
    }

    public void exhaust() {
        drain(value);
    }

    public void onFatigued(FatigueEffect effect) {
        effects.add(effect);
    }
}
