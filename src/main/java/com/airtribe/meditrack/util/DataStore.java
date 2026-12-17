package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.MedicalEntity;
import com.airtribe.meditrack.exception.InvalidDataException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Generic, synchronized in-memory store keyed by id (a HashMap that keeps insertion order). */
public class DataStore<T extends MedicalEntity> implements Iterable<T> {
    private final Map<Integer, T> items = new LinkedHashMap<>();

    public synchronized void add(T item) {
        if (items.putIfAbsent(item.getId(), item) != null) {
            throw new InvalidDataException("Duplicate id: " + item.getId());
        }
    }

    public synchronized Optional<T> find(int id) { return Optional.ofNullable(items.get(id)); }

    public synchronized boolean remove(int id) { return items.remove(id) != null; }

    /** Returns a snapshot, safe to iterate while others modify the store. */
    public synchronized List<T> all() { return new ArrayList<>(items.values()); }

    @Override
    public Iterator<T> iterator() { return all().iterator(); }
}
