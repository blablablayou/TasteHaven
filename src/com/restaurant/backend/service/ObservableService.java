package com.restaurant.backend.service;

import com.restaurant.backend.data.MockDatabase;

import java.util.ArrayList;
import java.util.List;

public abstract class ObservableService {

    protected final MockDatabase db;
    private final List<Runnable> listeners = new ArrayList<>();

    protected ObservableService(MockDatabase db) {
        this.db = db;
    }

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public void removeChangeListener(Runnable listener) {
        listeners.remove(listener);
    }

    protected void fireChanged() {
        for (Runnable r : new ArrayList<>(listeners)) {
            r.run();
        }
    }
}
