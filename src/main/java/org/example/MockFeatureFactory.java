package org.example;

import org.geotools.api.referencing.FactoryException;
import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.*;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.referencing.crs.DefaultGeographicCRS;

public class MockFeatureFactory {

    public static DefaultFeatureCollection createMockFeatureCollection() throws FactoryException {
        GeometryFactory geometryFactory = JTSFactoryFinder.getGeometryFactory(null);
        DefaultFeatureCollection featureCollection = new DefaultFeatureCollection();

        // Feature Type: Geometry base type with enhanced attributes
        SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
        typeBuilder.setName("MixedGeometryType");
        typeBuilder.setNamespaceURI("http://www.example.com/test");
        CoordinateReferenceSystem coordinateReferenceSystem = CRS.decode("EPSG:4326",false);
        typeBuilder.setCRS(DefaultGeographicCRS.WGS84);
        typeBuilder.add("geom", Geometry.class);
        typeBuilder.add("name", String.class);
        typeBuilder.add("type", String.class);
        typeBuilder.add("id", Integer.class);
        typeBuilder.add("category", String.class);
        typeBuilder.add("area", Double.class);
        typeBuilder.add("length", Double.class);
        SimpleFeatureType featureType = typeBuilder.buildFeatureType();

        SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(featureType);

        // Points
        for (int i = 0; i < 5; i++) {
            Point point = geometryFactory.createPoint(new Coordinate(i, i));
            featureBuilder.set("geom", point);
            featureBuilder.set("name", "Point #" + i);
            featureBuilder.set("type", "POINT");
            featureBuilder.set("id", i + 1);
            featureBuilder.set("category", "POI");
            featureBuilder.set("area", 0.0);
            featureBuilder.set("length", 0.0);
            featureCollection.add(featureBuilder.buildFeature("point." + i));
        }

        // LineStrings
        LineString line1 = geometryFactory.createLineString(new Coordinate[]{
            new Coordinate(0, 0), new Coordinate(1, 1), new Coordinate(2, 1), new Coordinate(3, 2)
        });
        featureBuilder.set("geom", line1);
        featureBuilder.set("name", "Road A");
        featureBuilder.set("type", "LINESTRING");
        featureBuilder.set("id", 6);
        featureBuilder.set("category", "Transportation");
        featureBuilder.set("area", 0.0);
        featureBuilder.set("length", line1.getLength());
        featureCollection.add(featureBuilder.buildFeature("linestring.1"));

        LineString line2 = geometryFactory.createLineString(new Coordinate[]{
            new Coordinate(5, 5), new Coordinate(6, 7), new Coordinate(8, 8)
        });
        featureBuilder.set("geom", line2);
        featureBuilder.set("name", "Road B");
        featureBuilder.set("type", "LINESTRING");
        featureBuilder.set("id", 7);
        featureBuilder.set("category", "Transportation");
        featureBuilder.set("area", 0.0);
        featureBuilder.set("length", line2.getLength());
        featureCollection.add(featureBuilder.buildFeature("linestring.2"));

        LineString line3 = geometryFactory.createLineString(new Coordinate[]{
            new Coordinate(10, 10), new Coordinate(11, 12), new Coordinate(13, 11), new Coordinate(15, 15)
        });
        featureBuilder.set("geom", line3);
        featureBuilder.set("name", "Road C");
        featureBuilder.set("type", "LINESTRING");
        featureBuilder.set("id", 8);
        featureBuilder.set("category", "Transportation");
        featureBuilder.set("area", 0.0);
        featureBuilder.set("length", line3.getLength());
        featureCollection.add(featureBuilder.buildFeature("linestring.3"));

        // Polygons
        Polygon polygon1 = geometryFactory.createPolygon(new Coordinate[]{
            new Coordinate(0, 0), new Coordinate(4, 0), new Coordinate(4, 4), 
            new Coordinate(0, 4), new Coordinate(0, 0)
        });
        featureBuilder.set("geom", polygon1);
        featureBuilder.set("name", "Building A");
        featureBuilder.set("type", "POLYGON");
        featureBuilder.set("id", 9);
        featureBuilder.set("category", "Building");
        featureBuilder.set("area", polygon1.getArea());
        featureBuilder.set("length", polygon1.getLength());
        featureCollection.add(featureBuilder.buildFeature("polygon.1"));

        Polygon polygon2 = geometryFactory.createPolygon(new Coordinate[]{
            new Coordinate(10, 10), new Coordinate(15, 10), 
            new Coordinate(12.5, 15), new Coordinate(10, 10)
        });
        featureBuilder.set("geom", polygon2);
        featureBuilder.set("name", "Park Area");
        featureBuilder.set("type", "POLYGON");
        featureBuilder.set("id", 10);
        featureBuilder.set("category", "Recreation");
        featureBuilder.set("area", polygon2.getArea());
        featureBuilder.set("length", polygon2.getLength());
        featureCollection.add(featureBuilder.buildFeature("polygon.2"));

        // Polygon with hole
        LinearRing shell = geometryFactory.createLinearRing(new Coordinate[]{
            new Coordinate(20, 20), new Coordinate(30, 20), new Coordinate(30, 30), 
            new Coordinate(20, 30), new Coordinate(20, 20)
        });
        LinearRing hole = geometryFactory.createLinearRing(new Coordinate[]{
            new Coordinate(23, 23), new Coordinate(27, 23), new Coordinate(27, 27), 
            new Coordinate(23, 27), new Coordinate(23, 23)
        });
        Polygon polygon3 = geometryFactory.createPolygon(shell, new LinearRing[]{hole});
        featureBuilder.set("geom", polygon3);
        featureBuilder.set("name", "Building B (with courtyard)");
        featureBuilder.set("type", "POLYGON");
        featureBuilder.set("id", 11);
        featureBuilder.set("category", "Building");
        featureBuilder.set("area", polygon3.getArea());
        featureBuilder.set("length", polygon3.getLength());
        featureCollection.add(featureBuilder.buildFeature("polygon.3"));

        return featureCollection;
    }
}
