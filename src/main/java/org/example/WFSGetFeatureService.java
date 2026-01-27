package org.example;

import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.filter.Filter;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.filter.text.cql2.CQLException;
import org.geotools.filter.text.ecql.ECQL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for applying CQL/ECQL filters to feature collections.
 * Demonstrates GeoTools filter capabilities for WFS GetFeature operations.
 */
public class WFSGetFeatureService {

    /**
     * Apply a single CQL filter to a feature collection.
     *
     * @param collection The source feature collection
     * @param cqlQuery   The CQL query string (e.g., "type = 'POLYGON'")
     * @return Filtered feature collection
     * @throws CQLException If the CQL query is malformed
     */
    public SimpleFeatureCollection applyFilter(SimpleFeatureCollection collection, String cqlQuery)
            throws CQLException {
        if (collection == null || cqlQuery == null || cqlQuery.trim().isEmpty()) {
            return collection;
        }

        Filter filter = ECQL.toFilter(cqlQuery);
        return collection.subCollection(filter);
    }

    /**
     * Apply multiple CQL filters combined with a logical operator.
     *
     * @param collection      The source feature collection
     * @param cqlQueries      List of CQL query strings
     * @param logicalOperator "AND" or "OR" to combine filters
     * @return Filtered feature collection
     * @throws CQLException If any CQL query is malformed
     */
    public SimpleFeatureCollection applyFilters(SimpleFeatureCollection collection, List<String> cqlQueries,
            String logicalOperator) throws CQLException {
        if (collection == null || cqlQueries == null || cqlQueries.isEmpty()) {
            return collection;
        }

        List<Filter> filters = new ArrayList<>();
        for (String cqlQuery : cqlQueries) {
            filters.add(ECQL.toFilter(cqlQuery));
        }

        Filter combinedFilter;
        if ("OR".equalsIgnoreCase(logicalOperator)) {
            combinedFilter = org.geotools.factory.CommonFactoryFinder.getFilterFactory(null).or(filters);
        } else {
            // Default to AND
            combinedFilter = org.geotools.factory.CommonFactoryFinder.getFilterFactory(null).and(filters);
        }

        return collection.subCollection(combinedFilter);
    }

    /**
     * Get the count of features that match a CQL filter without loading all features.
     *
     * @param collection The source feature collection
     * @param cqlQuery   The CQL query string
     * @return Number of matching features
     * @throws CQLException If the CQL query is malformed
     */
    public int getFilteredCount(SimpleFeatureCollection collection, String cqlQuery) throws CQLException {
        if (collection == null || cqlQuery == null || cqlQuery.trim().isEmpty()) {
            return collection != null ? collection.size() : 0;
        }

        Filter filter = ECQL.toFilter(cqlQuery);
        SimpleFeatureCollection filtered = collection.subCollection(filter);
        return filtered.size();
    }

    /**
     * Validate a CQL query syntax without executing it.
     *
     * @param cqlQuery The CQL query string to validate
     * @return true if valid, false if invalid
     */
    public boolean validateCQL(String cqlQuery) {
        if (cqlQuery == null || cqlQuery.trim().isEmpty()) {
            return false;
        }

        try {
            ECQL.toFilter(cqlQuery);
            return true;
        } catch (CQLException e) {
            return false;
        }
    }

    /**
     * Get detailed statistics about filtered results.
     *
     * @param collection The source feature collection
     * @param cqlQuery   The CQL query string
     * @return Map with statistics (total, matched, percentage)
     * @throws CQLException If the CQL query is malformed
     */
    public Map<String, Object> getFilterStatistics(SimpleFeatureCollection collection, String cqlQuery)
            throws CQLException {
        Map<String, Object> stats = new HashMap<>();

        int total = collection.size();
        int matched = getFilteredCount(collection, cqlQuery);
        double percentage = total > 0 ? (matched * 100.0 / total) : 0.0;

        stats.put("total", total);
        stats.put("matched", matched);
        stats.put("percentage", String.format("%.1f%%", percentage));

        return stats;
    }

    /**
     * Get a breakdown of features by type after applying a filter.
     *
     * @param collection The source feature collection
     * @param cqlQuery   The CQL query string
     * @return Map of geometry type to count
     * @throws CQLException If the CQL query is malformed
     */
    public Map<String, Integer> getTypeBreakdown(SimpleFeatureCollection collection, String cqlQuery)
            throws CQLException {
        Map<String, Integer> breakdown = new HashMap<>();

        SimpleFeatureCollection filtered = applyFilter(collection, cqlQuery);

        try (SimpleFeatureIterator iterator = filtered.features()) {
            while (iterator.hasNext()) {
                SimpleFeature feature = iterator.next();
                String type = (String) feature.getAttribute("type");
                if (type != null) {
                    breakdown.put(type, breakdown.getOrDefault(type, 0) + 1);
                }
            }
        }

        return breakdown;
    }

    /**
     * Get list of feature names that match a filter.
     *
     * @param collection The source feature collection
     * @param cqlQuery   The CQL query string
     * @return List of feature names
     * @throws CQLException If the CQL query is malformed
     */
    public List<String> getMatchingFeatureNames(SimpleFeatureCollection collection, String cqlQuery)
            throws CQLException {
        List<String> names = new ArrayList<>();

        SimpleFeatureCollection filtered = applyFilter(collection, cqlQuery);

        try (SimpleFeatureIterator iterator = filtered.features()) {
            while (iterator.hasNext()) {
                SimpleFeature feature = iterator.next();
                String name = (String) feature.getAttribute("name");
                if (name != null) {
                    names.add(name);
                }
            }
        }

        return names;
    }
}
