package org.example;

import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.filter.text.cql2.CQLException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            printHeader("CQL/ECQL Filter Testing Framework");
            
            // Initialize service and data
            WFSGetFeatureService service = new WFSGetFeatureService();
            SimpleFeatureCollection featureCollection = MockFeatureFactory.createMockFeatureCollection();
            
            printSection("SETUP");
            System.out.println("Created feature collection with " + featureCollection.size() + " features");
            System.out.println("  - 5 Points (Point #0 to Point #4)");
            System.out.println("  - 3 LineStrings (Road A, Road B, Road C)");
            System.out.println("  - 3 Polygons (Building A, Park Area, Building B with courtyard)");

            // ========== SPATIAL FILTERS ==========
            printSection("SPATIAL FILTERS");

            // Test 1: BBOX Filter
            testFilter(service, featureCollection, "BBOX(geom, 0, 0, 10, 10)", 
                "BBOX - Bounding Box Filter (0,0 to 10,10)");

            // Test 2: INTERSECTS with Polygon
            testFilter(service, featureCollection, "INTERSECTS(geom, POLYGON((2 2, 8 2, 8 8, 2 8, 2 2)))", 
                "INTERSECTS - Features intersecting with a polygon");

            // Test 3: WITHIN with Polygon
            testFilter(service, featureCollection, "WITHIN(geom, POLYGON((0 0, 5 0, 5 5, 0 5, 0 0)))", 
                "WITHIN - Features completely within a polygon");

            // Test 4: CONTAINS with Point
            testFilter(service, featureCollection, "CONTAINS(geom, POINT(2 2))", 
                "CONTAINS - Polygons containing a specific point");

            // Test 5: DWITHIN - Distance filter
            testFilter(service, featureCollection, "DWITHIN(geom, POINT(5 5), 3, meters)", 
                "DWITHIN - Features within 3 meters of point (5,5)");

            // Test 6: CROSSES - Geometries that cross
            testFilter(service, featureCollection, "CROSSES(geom, LINESTRING(0 0, 5 5))", 
                "CROSSES - Features crossing a diagonal line");

            // ========== ATTRIBUTE FILTERS ==========
            printSection("ATTRIBUTE FILTERS");

            // Test 7: Exact match
            testFilter(service, featureCollection, "name = 'Building A'", 
                "Exact Match - Find Building A");

            // Test 8: Type filter
            testFilter(service, featureCollection, "type = 'POLYGON'", 
                "Type Filter - All polygons");

            // Test 9: LIKE operator (pattern matching)
            testFilter(service, featureCollection, "name LIKE 'Road%'", 
                "LIKE Operator - All roads (starts with 'Road')");

            // Test 10: IN operator
            testFilter(service, featureCollection, "name IN ('Building A', 'Park Area', 'Point #0')", 
                "IN Operator - Specific named features");

            // Test 11: LIKE with wildcard
            testFilter(service, featureCollection, "name LIKE '%#%'", 
                "LIKE Operator - Features with '#' in name");

            // ========== LOGICAL OPERATORS ==========
            printSection("LOGICAL OPERATORS");

            // Test 12: AND operator
            testFilter(service, featureCollection, "type = 'POINT' AND BBOX(geom, 0, 0, 3, 3)", 
                "AND Operator - Points within small bbox");

            // Test 13: OR operator
            testFilter(service, featureCollection, "type = 'POLYGON' OR type = 'LINESTRING'", 
                "OR Operator - All polygons or linestrings");

            // Test 14: NOT operator
            testFilter(service, featureCollection, "NOT (type = 'POINT')", 
                "NOT Operator - Everything except points");

            // Test 15: Complex combination
            testFilter(service, featureCollection, "(type = 'POLYGON' AND name LIKE 'Building%') OR type = 'POINT'", 
                "Complex - Buildings OR all points");

            // Test 16: Multiple conditions with AND
            testFilter(service, featureCollection, "type = 'LINESTRING' AND name LIKE 'Road%' AND BBOX(geom, 0, 0, 10, 10)", 
                "Multiple AND - Roads in specific bbox");

            // ========== COMPARISON OPERATORS ==========
            printSection("COMPARISON OPERATORS");

            // Test 17: Not equals
            testFilter(service, featureCollection, "type <> 'POINT'", 
                "Not Equals - Non-point features");

            // Test 18: Multiple comparisons
            testFilter(service, featureCollection, "name >= 'Park' AND name <= 'Road Z'", 
                "Range - Alphabetical range (Park to Road Z)");

            // ========== NUMERIC ATTRIBUTE FILTERS ==========
            printSection("NUMERIC ATTRIBUTE FILTERS");

            // Test 19: ID range (note: "id" must be quoted as it's a reserved keyword in CQL)
            testFilter(service, featureCollection, "\"id\" > 5", 
                "ID Filter - Features with ID greater than 5");

            // Test 20: Area filter
            testFilter(service, featureCollection, "area > 0", 
                "Area Filter - Features with area greater than 0 (polygons)");

            // Test 21: Length filter
            testFilter(service, featureCollection, "length > 0 AND type <> 'POLYGON'", 
                "Length Filter - Non-polygon features with length > 0");

            // Test 22: BETWEEN operator (note: "id" must be quoted as it's a reserved keyword)
            testFilter(service, featureCollection, "\"id\" BETWEEN 5 AND 10", 
                "BETWEEN - Features with ID between 5 and 10");

            // Test 23: Category filter
            testFilter(service, featureCollection, "category = 'Building'", 
                "Category Filter - All buildings");

            // Test 24: Category with spatial
            testFilter(service, featureCollection, "category IN ('Building', 'Recreation') AND area > 10", 
                "Complex - Buildings or recreation areas larger than 10 sq units");

            // ========== COMBINED TESTS ==========
            printSection("COMBINED SPATIAL + ATTRIBUTE FILTERS");

            // Test 25: Spatial + Attribute
            testFilter(service, featureCollection, "type = 'POLYGON' AND INTERSECTS(geom, POLYGON((0 0, 5 0, 5 5, 0 5, 0 0)))", 
                "Polygons intersecting specific area");

            // Test 26: Multiple attributes + spatial
            testFilter(service, featureCollection, "(name LIKE 'Point%' OR name LIKE 'Building%') AND BBOX(geom, 0, 0, 10, 10)", 
                "Points or Buildings in bbox");

            // Test 27: Numeric + Spatial
            testFilter(service, featureCollection, "area > 15 AND BBOX(geom, 0, 0, 35, 35)", 
                "Large polygons (area > 15) within bbox");

            // Test 28: Category + Spatial + Numeric
            testFilter(service, featureCollection, "category = 'Transportation' AND length > 4 AND BBOX(geom, 0, 0, 20, 20)", 
                "Transportation features with length > 4 in specific area");

            // ========== MULTIPLE FILTERS TEST ==========
            printSection("MULTIPLE FILTERS WITH LOGICAL OPERATORS");

            // Test with AND combination
            List<String> andFilters = Arrays.asList("type = 'POINT'", "BBOX(geom, 0, 0, 3, 3)");
            testMultipleFilters(service, featureCollection, andFilters, "AND", 
                "Multiple filters combined with AND");

            // Test with OR combination
            List<String> orFilters = Arrays.asList("type = 'POLYGON'", "type = 'LINESTRING'");
            testMultipleFilters(service, featureCollection, orFilters, "OR", 
                "Multiple filters combined with OR");

            // ========== WFS RESPONSE GENERATION ==========
            printSection("WFS RESPONSE GENERATION");

            // Generate WFS responses for a filtered collection
            String testQuery = "type = 'POLYGON' AND INTERSECTS(geom, POLYGON((0 0, 15 0, 15 15, 0 15, 0 0)))";
            SimpleFeatureCollection filteredCollection = service.applyFilter(featureCollection, testQuery);
            
            System.out.println("Query: " + testQuery);
            System.out.println("Matched features: " + filteredCollection.size());

            WFSGetFeatureResponse wfsResponse = new WFSGetFeatureResponse();
            String xmlResponse110 = wfsResponse.processResponseWFS110(filteredCollection);
            String xmlResponse200 = wfsResponse.processResponseWFS200(filteredCollection);

            System.out.println("\n Generated WFS 1.1.0 response (" + filteredCollection.size() + " features)");
            System.out.println(" Generated WFS 2.0.0 response (" + filteredCollection.size() + " features)");
            
            // Optionally print a sample of the XML
            System.out.println("\nSample WFS 2.0.0 Response (first 500 chars):");
            System.out.println(xmlResponse200.substring(0, Math.min(500, xmlResponse200.length())) + "...");

            // ========== GETCAPABILITIES TEST ==========
            printSection("WFS GETCAPABILITIES");

            WFSGetCapabilitiesResponse capabilitiesResponse = new WFSGetCapabilitiesResponse();
            String capabilities200 = capabilitiesResponse.generateGetCapabilities200();

            System.out.println("Generated WFS 2.0.0 GetCapabilities response");
            System.out.println("Sample (first 500 chars):");
            System.out.println(capabilities200.substring(0, Math.min(500, capabilities200.length())) + "...");

            // ========== VALIDATION TEST ==========
            printSection("CQL VALIDATION");

            String[] testQueries = {
                "type = 'POLYGON'",
                "BBOX(geom, 0, 0, 10, 10)",
                "INVALID QUERY SYNTAX",
                "name LIKE 'Road%' AND type = 'LINESTRING'",
                "INTERSECTS(geom, INVALID)"
            };

            for (String query : testQueries) {
                boolean isValid = service.validateCQL(query);
                System.out.println((isValid ? "VALID:  " : "INVALID: ") + query);
            }

            printHeader("All Tests Completed Successfully!");

        } catch (Exception e) {
            System.err.println("\n[ERROR]: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test a single CQL filter and display results.
     */
    private static void testFilter(WFSGetFeatureService service, SimpleFeatureCollection collection, 
                                   String cqlQuery, String description) throws CQLException {
        System.out.println("\n[TEST] " + description);
        System.out.println("Query: " + cqlQuery);
        
        Map<String, Object> stats = service.getFilterStatistics(collection, cqlQuery);
        System.out.println("Results: " + stats.get("matched") + " / " + stats.get("total") + 
                          " features matched (" + stats.get("percentage") + ")");
        
        // Get type breakdown
        Map<String, Integer> breakdown = service.getTypeBreakdown(collection, cqlQuery);
        if (!breakdown.isEmpty()) {
            System.out.print("  Breakdown: ");
            breakdown.forEach((type, count) -> System.out.print(type + "(" + count + ") "));
            System.out.println();
        }
        
        // Get feature names
        List<String> names = service.getMatchingFeatureNames(collection, cqlQuery);
        if (!names.isEmpty() && names.size() <= 5) {
            System.out.println("  Features: " + String.join(", ", names));
        } else if (!names.isEmpty()) {
            System.out.println("  Sample features: " + String.join(", ", names.subList(0, Math.min(5, names.size()))));
        }
    }

    /**
     * Test multiple filters combined with logical operators.
     */
    private static void testMultipleFilters(WFSGetFeatureService service, SimpleFeatureCollection collection,
                                           List<String> queries, String operator, String description) 
                                           throws CQLException {
        System.out.println("\n[TEST] " + description);
        System.out.println("Queries: " + String.join(" " + operator + " ", queries));
        
        SimpleFeatureCollection filtered = service.applyFilters(collection, queries, operator);
        int total = collection.size();
        int matched = filtered.size();
        double percentage = (matched * 100.0 / total);
        
        System.out.println("Results: " + matched + " / " + total + 
                          " features matched (" + String.format("%.1f%%", percentage) + ")");
    }

    /**
     * Print a section header.
     */
    private static void printSection(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + title);
        System.out.println("=".repeat(60));
    }

    /**
     * Print a main header.
     */
    private static void printHeader(String title) {
        System.out.println("\n" + "█".repeat(60));
        System.out.println("  " + title);
        System.out.println("█".repeat(60));
    }
}
