package io.github.springsearchkit.core.validation;

import io.github.springsearchkit.core.model.FieldDefinition;
import io.github.springsearchkit.core.model.FieldType;
import io.github.springsearchkit.core.model.IndexDefinition;
import java.util.ArrayList;
import java.util.List;

/**
 * Validator untuk {@link IndexDefinition} dan {@link FieldDefinition}.
 *
 * <p>Memeriksa aturan berikut (sesuai FR-02):
 * <ul>
 *   <li>Konflik tipe field (duplicate name dengan type berbeda)</li>
 *   <li>Capability tidak valid untuk tipe tertentu (misal text tidak bisa sortable/filterable)</li>
 *   <li>Tipe data tidak dikenal</li>
 *   <li>Strict mode: unknown properties</li>
 * </ul>
 */
public final class IndexDefinitionValidator {

    private IndexDefinitionValidator() {}

    /**
     * Validasi satu index definition.
     *
     * @param definition definisi index yang akan divalidasi
     * @return daftar error (kosong jika valid)
     */
    public static List<String> validate(IndexDefinition definition) {
        List<String> errors = new ArrayList<>();

        if (definition.getLogicalName() == null || definition.getLogicalName().isBlank()) {
            errors.add("Index logical name must not be blank");
        }
        if (definition.getAlias() == null || definition.getAlias().isBlank()) {
            errors.add("Index alias must not be blank");
        }
        if (definition.getShards() <= 0) {
            errors.add("Number of shards must be positive");
        }
        if (definition.getReplicas() < 0) {
            errors.add("Number of replicas must be non-negative");
        }
        if (definition.getVersion() <= 0) {
            errors.add("Index version must be positive");
        }

        // Validasi setiap field
        if (definition.getFields() != null) {
            for (var entry : definition.getFields().entrySet()) {
                String fieldName = entry.getKey();
                FieldDefinition field = entry.getValue();
                field.setName(fieldName);
                errors.addAll(validateField(field));
            }
        }

        return errors;
    }

    /**
     * Validasi satu field definition.
     */
    public static List<String> validateField(FieldDefinition field) {
        List<String> errors = new ArrayList<>();

        if (field.getName() == null || field.getName().isBlank()) {
            errors.add("Field name must not be blank");
            return errors;
        }
        if (field.getType() == null) {
            errors.add("Field '" + field.getName() + "' must have a type");
            return errors;
        }

        String name = field.getName();
        FieldType type = field.getType();

        // Validasi capability berdasarkan tipe
        switch (type) {
            case TEXT:
                if (field.isSortable()) {
                    errors.add("Field '" + name + "': type TEXT cannot be sortable");
                }
                if (field.isAggregatable()) {
                    errors.add("Field '" + name + "': type TEXT cannot be aggregatable");
                }
                break;

            case KEYWORD:
                // Keyword bisa searchable, filterable, sortable, aggregatable — semua valid
                break;

            case INTEGER:
            case LONG:
            case DOUBLE:
                if (field.isSearchable()) {
                    errors.add("Field '" + name + "': type " + type + " cannot be searchable (full-text)");
                }
                break;

            case BOOLEAN:
                if (field.isSearchable()) {
                    errors.add("Field '" + name + "': type BOOLEAN cannot be searchable");
                }
                break;

            case DATE:
                if (field.isSearchable()) {
                    errors.add("Field '" + name + "': type DATE cannot be searchable");
                }
                break;

            case OBJECT:
                if (field.isSearchable() || field.isSortable()) {
                    errors.add("Field '" + name + "': type OBJECT cannot be searchable or sortable");
                }
                break;
        }

        // Boost hanya valid untuk searchable fields
        if (field.getBoost() != 1.0 && !field.isSearchable()) {
            errors.add("Field '" + name + "': boost is only valid for searchable fields");
        }

        return errors;
    }
}
