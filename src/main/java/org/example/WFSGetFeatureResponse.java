package org.example;

import net.opengis.wfs.WfsFactory;
import net.opengis.wfs20.FeatureCollectionType;
import net.opengis.wfs20.Wfs20Factory;
import org.geotools.api.feature.FeatureVisitor;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.gml3.GMLConfiguration;
import org.geotools.wfs.v2_0.WFSConfiguration;
import org.geotools.xsd.Encoder;

import javax.xml.namespace.QName;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class WFSGetFeatureResponse {

    private static final String GML_NAMESPACE = "http://www.opengis.net/gml";

    public String processResponseWFS200(SimpleFeatureCollection featureCollection) throws IOException {
        // 1. WFS 2.0 EMF model objesi oluştur
        Wfs20Factory factory = Wfs20Factory.eINSTANCE;
        FeatureCollectionType fcType = factory.createFeatureCollectionType();
        // fcType.setTimeStamp(new Date());
        int size = featureCollection.size();
        fcType.setNumberMatched(BigInteger.valueOf(size));
        fcType.setNumberReturned(BigInteger.valueOf(size));

        // 2. SimpleFeature'ları wfs:member olarak ekle
//        featureCollection.accepts((FeatureVisitor) feature -> {
//            fcType.getMember().add((SimpleFeature) feature);
//        }, null);
        fcType.getMember().add(featureCollection);

        // 3. WFSConfiguration kullanarak Encoder hazırla
        WFSConfiguration config = new WFSConfiguration();
        Encoder encoder = new Encoder(config);
        encoder.setIndenting(true);
        encoder.setOmitXMLDeclaration(false);  // <?xml ...?> dahil olsun
        encoder.getNamespaces().declarePrefix("wfs", "http://www.opengis.net/wfs/2.0");
        encoder.getNamespaces().declarePrefix("gml", "http://www.opengis.net/gml/3.2");

        // 4. encode et
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        QName qName = new QName("http://www.opengis.net/wfs/2.0", "FeatureCollection", "wfs");
        encoder.encode(fcType, qName, os);

        return os.toString(StandardCharsets.UTF_8);
    }

    public String processResponseWFS110(SimpleFeatureCollection featureCollection) throws IOException {
        // 1. WFS 1.1 EMF tipi oluştur
        WfsFactory factory = WfsFactory.eINSTANCE;
        net.opengis.wfs.FeatureCollectionType fcType = factory.createFeatureCollectionType();
        //fcType.setTimeStamp(new Date());
        int size = featureCollection.size();
        fcType.setNumberOfFeatures(BigInteger.valueOf(size));  // WFS 1.1 uses this instead of numberReturned
        fcType.setNumberOfFeatures(BigInteger.valueOf(size));

        // 2. SimpleFeature'ları wfs:featureMember olarak ekle
//        featureCollection.accepts((FeatureVisitor) feature -> {
//            fcType.getFeature().add( feature);
//        }, null);
        fcType.getFeature().add(featureCollection);


        // 3. Encoder yapılandırması
        org.geotools.wfs.v1_1.WFSConfiguration config = new org.geotools.wfs.v1_1.WFSConfiguration(); // from org.geotools.wfs.v1_1
        Encoder encoder = new Encoder(config);
        encoder.setIndenting(true);
        encoder.setOmitXMLDeclaration(false);
        encoder.getNamespaces().declarePrefix("wfs", "http://www.opengis.net/wfs");
        encoder.getNamespaces().declarePrefix("gml", "http://www.opengis.net/gml");

        // 4. Encode et
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        QName qName = new QName("http://www.opengis.net/wfs", "FeatureCollection", "wfs");
        encoder.encode(fcType, qName, os);

        return os.toString(StandardCharsets.UTF_8);
    }
}

