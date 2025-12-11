package sk.tuke.kpi.oop.game.items;

import sk.tuke.kpi.gamelib.ActorContainer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Backpack implements ActorContainer<Collectible> {

    private final String name;
    private final int capacity;
    private final List<Collectible> items;

    public Backpack(String name, int capacity) {
        this.name = name;
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    @Override
    public void add(Collectible actor) {
        if (actor == null) return;
        if (items.size() >= capacity) {
            throw new IllegalStateException(name + " is full");
        }
        items.add(actor);
    }

    @Override
    public void remove(Collectible actor) {
        if (actor == null) return;
        items.remove(actor);
    }

    @Override
    public Collectible peek() {
        if (items.isEmpty()) return null;
        return items.get(items.size() - 1);
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public List<Collectible> getContent() {
        return List.copyOf(items);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getSize() {
        return items.size();
    }

    @Override
    public Iterator<Collectible> iterator() {
        return items.iterator();
    }

    @Override
    public void shift() {
        if (items.size() <= 1) return;
        Collections.rotate(items, 1);
    }
}
