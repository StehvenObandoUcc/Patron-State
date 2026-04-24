package com.lockerflow.infrastructure.storage;

import com.lockerflow.domain.model.Locker;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LockerRepository {
    private final List<Locker> lockers;

    public LockerRepository(int size) {
        this.lockers = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            lockers.add(new Locker("LK-" + String.format("%03d", i)));
        }
    }

    public List<Locker> getAll() {
        return lockers;
    }

    public void addLocker(Locker locker) {
        if (findById(locker.getId()).isEmpty()) {
            this.lockers.add(locker);
        } else {
            throw new IllegalArgumentException("El casillero " + locker.getId() + " ya existe.");
        }
    }

    public void removeLocker(String id) {
        lockers.removeIf(l -> l.getId().equals(id));
    }

    public Optional<Locker> findById(String id) {
        return lockers.stream()
            .filter(l -> l.getId().equals(id))
            .findFirst();
    }
}
