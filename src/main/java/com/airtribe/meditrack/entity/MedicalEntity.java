package com.airtribe.meditrack.entity;

import java.io.Serializable;

/** Base class giving every record an identity and a description. */
public abstract class MedicalEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;

    protected MedicalEntity(int id) { this.id = id; }

    public int getId() { return id; }

    public abstract String describe();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((MedicalEntity) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return describe(); }
}
