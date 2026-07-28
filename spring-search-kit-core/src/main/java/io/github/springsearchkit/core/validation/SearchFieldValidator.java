package io.github.springsearchkit.core.validation;

import io.github.springsearchkit.core.model.FieldDefinition;
import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.search.SearchQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Validator untuk field capabilities dalam search request.
 *
 * <p>Memastikan (FR-06):
 * <ul>
 *   <li>Hanya field searchable yang bisa dipakai di searchFields</li>
 *   <li>Hanya field filterable yang bisa dipakai di filters</li>
 *   <li>Hanya field sortable yang bisa dipakai di sort</li>
 * </ul>
 */
public final class SearchFieldValidator {

    private SearchFieldValidator() {}

    public static List<String> validate(SearchQuery request, IndexDefinition indexDef) {
        List<String> errors = new ArrayList<>();
        Map<String, FieldDefinition> fields = indexDef.getFields();
        if (fields == null) return errors;

        if (request.getSearchFields() != null) {
            for (String fieldName : request.getSearchFields()) {
                FieldDefinition field = fields.get(fieldName);
                if (field == null) {
                    errors.add("Field '" + fieldName + "' does not exist in index '" + indexDef.getLogicalName() + "'");
                } else if (!field.isSearchable()) {
                    errors.add("Field '" + fieldName + "' is not searchable");
                }
            }
        }

        if (request.getFilters() != null) {
            for (String fieldName : request.getFilters().keySet()) {
                FieldDefinition field = fields.get(fieldName);
                if (field == null) {
                    errors.add("Field '" + fieldName + "' does not exist");
                } else if (!field.isFilterable()) {
                    errors.add("Field '" + fieldName + "' is not filterable");
                }
            }
        }

        if (request.getRanges() != null) {
            for (String fieldName : request.getRanges().keySet()) {
                FieldDefinition field = fields.get(fieldName);
                if (field == null) {
                    errors.add("Field '" + fieldName + "' does not exist");
                } else if (!field.isFilterable()) {
                    errors.add("Field '" + fieldName + "' is not filterable (used in range)");
                }
            }
        }

        if (request.getSort() != null) {
            for (var sortCriteria : request.getSort()) {
                FieldDefinition field = fields.get(sortCriteria.field());
                if (field == null) {
                    errors.add("Field '" + sortCriteria.field() + "' does not exist");
                } else if (!field.isSortable()) {
                    errors.add("Field '" + sortCriteria.field() + "' is not sortable");
                }
            }
        }

        return errors;
    }
}
