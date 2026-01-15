package org.example;

import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.factory.CommonFactoryFinder;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.filter.text.ecql.ECQL;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== WFS GetCapabilities Test ===\n");

            WFSGetCapabilitiesResponse capabilitiesResponse = new WFSGetCapabilitiesResponse();
            // String capabilities110 = capabilitiesResponse.processGetCapabilitiesWFS110();
            String capabilities200 = capabilitiesResponse.generateGetCapabilities200();

            System.out.println("WFS 2.0.0 GetCapabilities Response:");
            System.out.println(capabilities200);

            System.out.println("\n\n=== WFS GetFeature Test ===\n");

            SimpleFeatureCollection featureCollection = MockFeatureFactory.createMockFeatureCollection();

            System.out.println("Created feature collection with " + featureCollection.size() + " features");

            // BBOX Filter uygula
            FilterFactory ff = CommonFactoryFinder.getFilterFactory(null);
            Filter bboxFilter = ff.bbox(ff.property("geom"),
                    ff.literal(new org.geotools.geometry.jts.ReferencedEnvelope(0, 10, 0, 10,
                            org.geotools.referencing.crs.DefaultGeographicCRS.WGS84)));

            SimpleFeatureCollection filteredCollection = featureCollection.subCollection(bboxFilter);

            System.out.println(
                    "Filtered feature collection (BBOX 0,0,10,10) with " + filteredCollection.size() + " features");

            // CQL INTERSECTS Filter
            String cqlFilter = "INTERSECTS(geom, POLYGON((2 2, 8 2, 8 8, 2 8, 2 2)))";
            Filter intersectsFilter = ECQL.toFilter(cqlFilter);

            SimpleFeatureCollection cqlFiltered = featureCollection.subCollection(intersectsFilter);

            System.out
                    .println("CQL Filtered feature collection (INTERSECTS) with " + cqlFiltered.size() + " features\n");

            // CQL Filtered collection ile WFS response
            WFSGetFeatureResponse response = new WFSGetFeatureResponse();
            String xmlResponse = response.processResponseWFS110(cqlFiltered);
            String xmlResponse2 = response.processResponseWFS200(cqlFiltered);

            System.out.println("\nWFS GetFeature Response XML: 110");
            System.out.println(xmlResponse);

            System.out.println("\nWFS GetFeature Response XML: 200");
            System.out.println(xmlResponse2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}