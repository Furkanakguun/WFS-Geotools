# WFS-GeoTools

Testing project for WFS (Web Feature Service) operations and CQL/ECQL filter capabilities using GeoTools.

[![Java](https://img.shields.io/badge/Java-11-blue.svg)](https://openjdk.org)
[![GeoTools](https://img.shields.io/badge/GeoTools-31.0-green.svg)](https://geotools.org)
[![JTS](https://img.shields.io/badge/JTS-1.19.0-orange.svg)](https://github.com/locationtech/jts)
[![Maven](https://img.shields.io/badge/Maven-3.6+-red.svg)](https://maven.apache.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## About

This project demonstrates GeoTools capabilities for working with WFS services. It includes a test framework for CQL/ECQL filters and generates WFS-compliant XML responses for GetCapabilities and GetFeature operations.

**Main Components:**
- WFS 1.1.0 and 2.0.0 response generation
- CQL/ECQL filter testing (spatial, attribute, logical operators)
- Mock feature collection with various geometry types

## Dependencies

### Core Libraries
- **GeoTools 31.0** - Main geospatial library
- **JTS Topology Suite 1.19.0** - Geometry operations
- **JAXB 2.3.1** - XML binding for Java 11+

### GeoTools Modules
- `gt-main`, `gt-api`, `gt-referencing`, `gt-metadata`
- `gt-epsg-hsql` - Coordinate reference systems
- `gt-xsd-wfs`, `gt-xsd-gml3`, `gt-xsd-filter` - WFS/GML encoding
- `gt-cql` - CQL query parsing

### Additional
- `org.jvnet.ogc:wfs-v_2_0` 2.6.1
- Eclipse EMF 2.15.0

## WFS GetFeature

The `WFSGetFeatureService` class provides methods to filter feature collections using CQL queries. It supports:

- **Single filters**: Apply one CQL query to a collection
- **Multiple filters**: Combine queries with AND/OR operators
- **Statistics**: Get match counts and type breakdowns
- **Validation**: Check CQL syntax before execution

Example usage:
```java
WFSGetFeatureService service = new WFSGetFeatureService();
SimpleFeatureCollection collection = MockFeatureFactory.createMockFeatureCollection();

// Apply a spatial filter
SimpleFeatureCollection filtered = service.applyFilter(collection, 
    "INTERSECTS(geom, POLYGON((0 0, 10 0, 10 10, 0 10, 0 0)))");

// Get statistics
Map<String, Object> stats = service.getFilterStatistics(collection, "type = 'POLYGON'");
```

The project generates WFS responses in both 1.1.0 and 2.0.0 formats with proper GML 3.2 encoding.

## CQL/ECQL Filters

The project tests various CQL filter types:

**Spatial Filters:**
```
BBOX(geom, minX, minY, maxX, maxY)
INTERSECTS(geom, POLYGON((x1 y1, x2 y2, ...)))
WITHIN(geom, POLYGON(...))
CONTAINS(geom, POINT(x y))
DWITHIN(geom, POINT(x y), distance, units)
CROSSES(geom, LINESTRING(...))
```

**Attribute Filters:**
```
name = 'Building A'
type IN ('POLYGON', 'LINESTRING')
name LIKE 'Road%'
area > 10
"id" BETWEEN 5 AND 10
```

**Logical Operators:**
```
type = 'POINT' AND BBOX(geom, 0, 0, 10, 10)
type = 'POLYGON' OR type = 'LINESTRING'
NOT (type = 'POINT')
category = 'Building' AND area > 15 AND INTERSECTS(geom, POLYGON(...))
```

### Important: Reserved Keywords

If you use attribute names that are CQL reserved keywords, escape them with double quotes:

```java
"\"id\" > 5"                    // Correct - id is reserved
"id > 5"                        // Error - parser fails

"\"type\" = 'POLYGON'"          // If type conflicts
"name LIKE 'Road%'"             // No escape needed
```

**Common reserved keywords:** `id`, `in`, `not`, `and`, `or`, `like`, `between`, `is`, `null`, `point`, `linestring`, `polygon`, `multipoint`, `multilinestring`, `multipolygon`

## License

MIT License - Copyright (c) 2026 Furkan Akgun
