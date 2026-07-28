package io.github.springsearchkit.core.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * Definisi satu field dalam index.
 *
 * <p>Menentukan tipe data dan capability apa saja yang didukung field ini
 * (searchable, filterable, sortable, aggregatable).</p>
 */
public class FieldDefinition {

    @NotBlank
    private String name;

    @NotNull
    private FieldType type = FieldType.TEXT;

    private boolean searchable;
    private boolean filterable;
    private boolean sortable;
    private boolean aggregatable;
    private double boost = 1.0;
    private String analyzer;

    public FieldDefinition() {}

    public FieldDefinition(String name, FieldType type) {
        this.name = name;
        this.type = type;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public FieldType getType() { return type; }
    public void setType(FieldType type) { this.type = type; }

    public boolean isSearchable() { return searchable; }
    public void setSearchable(boolean searchable) { this.searchable = searchable; }

    public boolean isFilterable() { return filterable; }
    public void setFilterable(boolean filterable) { this.filterable = filterable; }

    public boolean isSortable() { return sortable; }
    public void setSortable(boolean sortable) { this.sortable = sortable; }

    public boolean isAggregatable() { return aggregatable; }
    public void setAggregatable(boolean aggregatable) { this.aggregatable = aggregatable; }

    public double getBoost() { return boost; }
    public void setBoost(double boost) { this.boost = boost; }

    public String getAnalyzer() { return analyzer; }
    public void setAnalyzer(String analyzer) { this.analyzer = analyzer; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FieldDefinition that)) return false;
        return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
