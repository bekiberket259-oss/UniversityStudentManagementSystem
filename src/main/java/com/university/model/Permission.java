package com.university.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a granular permission (e.g., STUDENT_CREATE, GRADE_UPDATE).
 */
public class Permission implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;               // e.g., "STUDENT_CREATE"
    private String description;        // Human‑readable explanation

    public Permission() {}

    public Permission(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Permission that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}