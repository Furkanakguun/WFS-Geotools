package org.example;

import net.opengis.fes20.*;
import net.opengis.ows11.*;
import net.opengis.wfs20.WFSCapabilitiesType;
import net.opengis.wfs20.Wfs20Factory;

import org.geotools.wfs.v2_0.WFSConfiguration;
import org.geotools.xsd.Encoder;

import javax.xml.namespace.QName;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Generates WFS 2.0.0 GetCapabilities response using GeoTools and EMF bindings.
 */
public class WFSGetCapabilitiesResponse {

    private final Wfs20Factory wfsFactory = Wfs20Factory.eINSTANCE;
    private final Ows11Factory owsFactory = Ows11Factory.eINSTANCE;
    private final Fes20Factory fesFactory = Fes20Factory.eINSTANCE;

    /**
     * Generates the XML content for WFS 2.0.0 GetCapabilities.
     *
     * @return Logically valid XML string of the GetCapabilities response.
     * @throws IOException If encoding fails.
     */
    public String generateGetCapabilities200() throws IOException {
        // 1. Root Element: WFS_Capabilities
        WFSCapabilitiesType capabilities = wfsFactory.createWFSCapabilitiesType();
        capabilities.setVersion("2.0.0");

        // 2. ServiceIdentification
        capabilities.setServiceIdentification(createServiceIdentification());

        // 3. ServiceProvider
        capabilities.setServiceProvider(createServiceProvider());

        // 4. OperationsMetadata
        capabilities.setOperationsMetadata(createOperationsMetadata());

        // 5. FeatureTypeList
        capabilities.setFeatureTypeList(createFeatureTypeList());

        // 6. Filter_Capabilities
        capabilities.setFilterCapabilities(createFilterCapabilities());

        // Encode to XML
        return encodeCapabilities(capabilities);
    }

    /**
     * Creates the ServiceIdentification section.
     */
    private ServiceIdentificationType createServiceIdentification() {
        ServiceIdentificationType serviceID = owsFactory.createServiceIdentificationType();

        LanguageStringType title = owsFactory.createLanguageStringType();
        title.setValue("WFS");
        serviceID.getTitle().add(title);

        LanguageStringType abstractText = owsFactory.createLanguageStringType();
        abstractText.setValue(
                "Web Feature Service maintained by BFS Software Technologies Inc., contact fakgun@bfs.com.tr");
        serviceID.getAbstract().add(abstractText);

        KeywordsType keywords = owsFactory.createKeywordsType();
        addKeyword(keywords, "Country");
        addKeyword(keywords, "Feature");
        serviceID.getKeywords().add(keywords);

        serviceID.setServiceType(owsFactory.createCodeType());
        serviceID.getServiceType().setValue("WFS");
        serviceID.setServiceTypeVersion("2.0.0");
        serviceID.setFees("None");
        // serviceID.getAccessConstraints().add("None"); // Type safety issue

        return serviceID;
    }

    /**
     * Creates the ServiceProvider section.
     */
    private ServiceProviderType createServiceProvider() {
        ServiceProviderType serviceProvider = owsFactory.createServiceProviderType();
        serviceProvider.setProviderName("BFS Software Technologies Inc.");

        OnlineResourceType providerSite = owsFactory.createOnlineResourceType();
        providerSite.setHref("http://bfs-studio.com.tr");
        serviceProvider.setProviderSite(providerSite);

        ResponsiblePartySubsetType serviceContact = owsFactory.createResponsiblePartySubsetType();
        serviceContact.setIndividualName("Furkan Akgun");
        serviceContact.setPositionName("Software Engineer");

        ContactType contactInfo = owsFactory.createContactType();

        TelephoneType phone = owsFactory.createTelephoneType();
        contactInfo.setPhone(phone);

        AddressType address = owsFactory.createAddressType();
        address.setCity("Ankara");
        address.setPostalCode("06531");
        address.setCountry("Turkey");
        contactInfo.setAddress(address);

        OnlineResourceType contactSite = owsFactory.createOnlineResourceType();
        contactSite.setHref("http://bfs-studio.com.tr");
        contactInfo.setOnlineResource(contactSite);

        contactInfo.setHoursOfService("24x7");
        contactInfo.setContactInstructions("Please send e-mail or make a phone call.");
        serviceContact.setContactInfo(contactInfo);

        CodeType role = owsFactory.createCodeType();
        role.setValue("PointOfContact");
        serviceContact.setRole(role);

        serviceProvider.setServiceContact(serviceContact);
        return serviceProvider;
    }

    /**
     * Creates the OperationsMetadata section.
     */
    private OperationsMetadataType createOperationsMetadata() {
        OperationsMetadataType opsMetadata = owsFactory.createOperationsMetadataType();

        // Operation: GetCapabilities
        opsMetadata.getOperation().add(createOperation("GetCapabilities", true));

        // Operation: DescribeFeatureType
        opsMetadata.getOperation().add(createOperation("DescribeFeatureType", false));

        // Operation: GetFeature
        OperationType opGetFeature = createOperation("GetFeature", false);
        addParameter(opGetFeature, "typeNames", new String[] {});
        addParameter(opGetFeature, "srsName", new String[] {});
        addParameter(opGetFeature, "bbox", new String[] {});
        addParameter(opGetFeature, "filter", new String[] {});
        addParameter(opGetFeature, "propertyName", new String[] {});
        addParameter(opGetFeature, "sortBy", new String[] {});
        addParameter(opGetFeature, "count", new String[] {});
        addParameter(opGetFeature, "startIndex", new String[] {});
        addParameter(opGetFeature, "resultType", new String[] { "results", "hits" });
        addParameter(opGetFeature, "outputFormat",
                new String[] { "application/gml+xml; version=3.2", "application/json" });
        addParameter(opGetFeature, "resolve", new String[] { "none", "local" });

        addConstraint(opGetFeature, "PagingIsTransactionSafe", "FALSE");
        addConstraint(opGetFeature, "CountDefault", "1000000");

        opsMetadata.getOperation().add(opGetFeature);

        // Global Constraints
        addConstraint(opsMetadata, "ImplementsBasicWFS", "TRUE");
        addConstraint(opsMetadata, "ImplementsTransactionalWFS", "FALSE");
        addConstraint(opsMetadata, "ImplementsLockingWFS", "FALSE");
        addConstraint(opsMetadata, "KVPEncoding", "TRUE");
        addConstraint(opsMetadata, "XMLEncoding", "TRUE");
        addConstraint(opsMetadata, "SOAPEncoding", "FALSE");
        addConstraint(opsMetadata, "ImplementsInheritance", "FALSE");
        addConstraint(opsMetadata, "ImplementsRemoteResolve", "FALSE");
        addConstraint(opsMetadata, "ImplementsResultPaging", "TRUE");
        addConstraint(opsMetadata, "ImplementsStandardJoins", "FALSE");
        addConstraint(opsMetadata, "ImplementsSpatialJoins", "FALSE");
        addConstraint(opsMetadata, "ImplementsTemporalJoins", "FALSE");
        addConstraint(opsMetadata, "ImplementsFeatureVersioning", "FALSE");
        addConstraint(opsMetadata, "ManageStoredQueries", "FALSE");

        // QueryExpressions
        DomainType queryExpr = owsFactory.createDomainType();
        queryExpr.setName("QueryExpressions");
        queryExpr.setAllowedValues(owsFactory.createAllowedValuesType());
        ValueType val1 = owsFactory.createValueType();
        val1.setValue("wfs:Query");
        ValueType val2 = owsFactory.createValueType();
        val2.setValue("wfs:StoredQuery");
        queryExpr.getAllowedValues().getValue().add(val1);
        queryExpr.getAllowedValues().getValue().add(val2);
        opsMetadata.getConstraint().add(queryExpr);

        return opsMetadata;
    }

    /**
     * Helper to create a basic OperationType with DCP and parameters if needed.
     */
    private OperationType createOperation(String name, boolean isGetCapabilities) {
        OperationType op = owsFactory.createOperationType();
        op.setName(name);

        DCPType dcp = owsFactory.createDCPType();
        HTTPType http = owsFactory.createHTTPType();
        RequestMethodType method = owsFactory.createRequestMethodType();
        method.setHref("http://localhost:8081/wfs/public");
        http.getGet().add(method);
        http.getPost().add(method);
        dcp.setHTTP(http);
        op.getDCP().add(dcp);

        if (isGetCapabilities) {
            addParameter(op, "AcceptVersions", new String[] { "2.0.0" });
            addParameter(op, "AcceptFormats", new String[] { "text/xml" });
            addParameter(op, "Sections", new String[] {
                    "ServiceIdentification", "ServiceProvider", "OperationsMetadata",
                    "FeatureTypeList", "Filter_Capabilities" });
        } else if ("DescribeFeatureType".equals(name)) {
            addParameter(op, "typeName", new String[] {});
            addParameter(op, "outputFormat", new String[] { "application/gml+xml; version=3.2" });
        }

        return op;
    }

    /**
     * Creates the FeatureTypeList section.
     */
    private net.opengis.wfs20.FeatureTypeListType createFeatureTypeList() {
        net.opengis.wfs20.FeatureTypeListType featureTypeList = wfsFactory.createFeatureTypeListType();

        // 1. Country
        featureTypeList.getFeatureType().add(createFeatureType(
                "http://localhost/WorldCountries", "Country", "ctry", "Countries of the World",
                "Describes the general properties of the world countries.",
                new String[] { "capital", "population", "country", "continent", "region" },
                -180.0, -90.0, 180.0, 90.0, null));

        // 2. Cities
        featureTypeList.getFeatureType().add(createFeatureType(
                "http://localhost/WorldCities", "Cities", "wc", "Cities of the World",
                "Describes the general properties of the world cities.",
                new String[] { "city", "population", "country" },
                -180.0, -90.0, 180.0, 90.0,
                Arrays.asList("urn:ogc:def:crs:EPSG::9804", "urn:ogc:def:crs:EPSG::9805",
                        "urn:ogc:def:crs:EPSG::9807")));

        // 3. Turkey
        featureTypeList.getFeatureType().add(createFeatureType(
                "http://localhost/TurkeyCities", "Turkey", "tc", "Cities of Turkey",
                "Describes the general properties of the cities in Turkey.",
                new String[] { "city", "turkey" },
                26.0, 36.0, 45.0, 42.0,
                Arrays.asList("urn:ogc:def:crs:EPSG::9804", "urn:ogc:def:crs:EPSG::9805",
                        "urn:ogc:def:crs:EPSG::9807")));

        return featureTypeList;
    }

    /**
     * Helper to create a fully populated FeatureTypeType.
     */
    private net.opengis.wfs20.FeatureTypeType createFeatureType(
            String nsUri, String localPart, String prefix,
            String titleStr, String abstractStr, String[] keywordsArr,
            double minX, double minY, double maxX, double maxY,
            java.util.List<String> otherCRSs) {

        net.opengis.wfs20.FeatureTypeType ft = wfsFactory.createFeatureTypeType();
        ft.setName(new QName(nsUri, localPart, prefix));

        net.opengis.wfs20.TitleType title = wfsFactory.createTitleType();
        title.setValue(titleStr);
        ft.getTitle().add(title);

        net.opengis.wfs20.AbstractType abs = wfsFactory.createAbstractType();
        abs.setValue(abstractStr);
        ft.getAbstract().add(abs);

        KeywordsType keywords = owsFactory.createKeywordsType();
        for (String key : keywordsArr) {
            addKeyword(keywords, key);
        }
        ft.getKeywords().add(keywords);

        ft.setDefaultCRS("urn:ogc:def:crs:EPSG::4326");
        if (otherCRSs != null) {
            ft.getOtherCRS().addAll(otherCRSs);
        }

        net.opengis.wfs20.OutputFormatListType formats = wfsFactory.createOutputFormatListType();
        formats.getFormat().add("application/gml+xml; version=3.2");
        ft.setOutputFormats(formats);

        net.opengis.ows11.WGS84BoundingBoxType bbox = owsFactory.createWGS84BoundingBoxType();
        bbox.setLowerCorner(Arrays.asList(minX, minY));
        bbox.setUpperCorner(Arrays.asList(maxX, maxY));
        ft.getWGS84BoundingBox().add(bbox);

        return ft;
    }

    /**
     * Creates the Filter_Capabilities section.
     */
    private FilterCapabilitiesType createFilterCapabilities() {
        FilterCapabilitiesType filterCapabilities = fesFactory.createFilterCapabilitiesType();
        // Conformance
        ConformanceType conformance = fesFactory.createConformanceType();
        addConstraint(conformance, "ImplementsQuery", "TRUE");
        addConstraint(conformance, "ImplementsAdHocQuery", "TRUE");
        addConstraint(conformance, "ImplementsMinStandardFilter", "TRUE");
        addConstraint(conformance, "ImplementsStandardFilter", "TRUE");
        addConstraint(conformance, "ImplementsSpatialFilter", "TRUE");
        addConstraint(conformance, "ImplementsTemporalFilter", "TRUE");
        addConstraint(conformance, "ImplementsSorting", "TRUE");
        addConstraint(conformance, "ImplementsFunctions", "FALSE");
        addConstraint(conformance, "ImplementsVersionNav", "FALSE");
        filterCapabilities.setConformance(conformance);

        // Id_Capabilities
        IdCapabilitiesType idCapabilities = fesFactory.createIdCapabilitiesType();
        ResourceIdentifierType resourceId = fesFactory.createResourceIdentifierType();
        resourceId.setName(new QName("http://www.opengis.net/fes/2.0", "ResourceId"));
        idCapabilities.getResourceIdentifier().add(resourceId);
        filterCapabilities.setIdCapabilities(idCapabilities);

        // Scalar_Capabilities
        ScalarCapabilitiesType scalarCaps = fesFactory.createScalarCapabilitiesType();
        scalarCaps.setLogicalOperators(fesFactory.createLogicalOperatorsType());
        ComparisonOperatorsType compOps = fesFactory.createComparisonOperatorsType();
        for (String op : new String[] { "EqualTo", "NotEqualTo", "LessThan",
                "GreaterThan", "LessThanOrEqualTo", "GreaterThanOrEqualTo",
                "Like", "Between", "NullCheck" }) {
            addComparisonOperator(compOps, op);
        }
        scalarCaps.setComparisonOperators(compOps);
        filterCapabilities.setScalarCapabilities(scalarCaps);

        // Spatial_Capabilities
        SpatialCapabilitiesType spatialCaps = fesFactory.createSpatialCapabilitiesType();
        GeometryOperandsType geomOperands = fesFactory.createGeometryOperandsType();
        addGeometryOperand(geomOperands, "Envelope");
        addGeometryOperand(geomOperands, "Point");
        addGeometryOperand(geomOperands, "MultiPoint");
        addGeometryOperand(geomOperands, "LineString");
        addGeometryOperand(geomOperands, "MultiLineString");
        addGeometryOperand(geomOperands, "Polygon");
        addGeometryOperand(geomOperands, "MultiPolygon");
        addGeometryOperand(geomOperands, "GeometryCollection");
        spatialCaps.setGeometryOperands(geomOperands);

        SpatialOperatorsType spatialOps = fesFactory.createSpatialOperatorsType();
        for (String op : new String[] { "BBOX", "Equals", "Disjoint", "Intersects", "Touches", "Crosses", "Within",
                "Contains", "Overlaps", "DWithin", "Beyond" }) {
            addSpatialOperator(spatialOps, op);
        }
        spatialCaps.setSpatialOperators(spatialOps);
        filterCapabilities.setSpatialCapabilities(spatialCaps);

        // Temporal_Capabilities
        TemporalCapabilitiesType temporalCaps = fesFactory.createTemporalCapabilitiesType();
        TemporalOperandsType tempOperands = fesFactory.createTemporalOperandsType();
        addTemporalOperand(tempOperands, "TimeInstant");
        addTemporalOperand(tempOperands, "TimePeriod");
        temporalCaps.setTemporalOperands(tempOperands);

        TemporalOperatorsType tempOps = fesFactory.createTemporalOperatorsType();
        for (String op : new String[] { "After", "Before", "During", "Begins", "Ends", "TEquals" }) {
            addTemporalOperator(tempOps, op);
        }
        temporalCaps.setTemporalOperators(tempOps);
        filterCapabilities.setTemporalCapabilities(temporalCaps);

        return filterCapabilities;
    }

    // --- Helper Methods ---

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private void addTemporalOperator(TemporalOperatorsType tempOps, String name) {
        TemporalOperatorType op = fesFactory.createTemporalOperatorType();
        op.setName(name);
        ((java.util.List) tempOps.getOperators()).add(op);
    }

    private void addKeyword(KeywordsType keywords, String value) {
        LanguageStringType kw = owsFactory.createLanguageStringType();
        kw.setValue(value);
        keywords.getKeyword().add(kw);
    }

    private void addConstraint(ConformanceType conformance, String name, String value) {
        DomainType constraint = owsFactory.createDomainType();
        constraint.setName(name);
        constraint.setDefaultValue(owsFactory.createValueType());
        constraint.getDefaultValue().setValue(value);
        constraint.setNoValues(owsFactory.createNoValuesType());
        conformance.getConstraint().add(constraint);
    }

    private void addConstraint(OperationsMetadataType opsMetadata, String name, String value) {
        DomainType constraint = owsFactory.createDomainType();
        constraint.setName(name);
        constraint.setDefaultValue(owsFactory.createValueType());
        constraint.getDefaultValue().setValue(value);
        constraint.setNoValues(owsFactory.createNoValuesType());
        opsMetadata.getConstraint().add(constraint);
    }

    private void addConstraint(OperationType op, String name, String value) {
        DomainType constraint = owsFactory.createDomainType();
        constraint.setName(name);
        constraint.setDefaultValue(owsFactory.createValueType());
        constraint.getDefaultValue().setValue(value);
        constraint.setNoValues(owsFactory.createNoValuesType());
        op.getConstraint().add(constraint);
    }

    private void addParameter(OperationType op, String name, String[] values) {
        DomainType parameter = owsFactory.createDomainType();
        parameter.setName(name);

        if (values.length > 0) {
            parameter.setAllowedValues(owsFactory.createAllowedValuesType());
            for (String val : values) {
                ValueType vt = owsFactory.createValueType();
                vt.setValue(val);
                parameter.getAllowedValues().getValue().add(vt);
            }
        } else {
            parameter.setAllowedValues(owsFactory.createAllowedValuesType());
        }

        op.getParameter().add(parameter);
    }

    private void addGeometryOperand(GeometryOperandsType operands, String localPart) {
        GeometryOperandType op = fesFactory.createGeometryOperandType();
        op.setName(new QName("http://www.opengis.net/gml/3.2", localPart));
        operands.getGeometryOperand().add(op);
    }

    private void addTemporalOperand(TemporalOperandsType operands, String localPart) {
        TemporalOperandType op = fesFactory.createTemporalOperandType();
        op.setName(new QName("http://www.opengis.net/gml/3.2", localPart));
        operands.getTemporalOperand().add(op);
    }

    private void addSpatialOperator(SpatialOperatorsType spatialOps, String name) {
        SpatialOperatorType op = fesFactory.createSpatialOperatorType();
        op.setName(name);
        spatialOps.getOperators().add(op);
    }

    private void addComparisonOperator(ComparisonOperatorsType compOps, String name) {
        ComparisonOperatorType op = fesFactory.createComparisonOperatorType();
        op.setName(name);
        compOps.getOperators().add(op);
    }

    private String encodeCapabilities(WFSCapabilitiesType capabilities) throws IOException {
        WFSConfiguration config = new WFSConfiguration();
        Encoder encoder = new Encoder(config);
        encoder.setIndenting(true);
        encoder.setOmitXMLDeclaration(false);
        encoder.getNamespaces().declarePrefix("wfs", "http://www.opengis.net/wfs/2.0");
        encoder.getNamespaces().declarePrefix("ows", "http://www.opengis.net/ows/1.1");
        encoder.getNamespaces().declarePrefix("gml", "http://www.opengis.net/gml/3.2");
        encoder.getNamespaces().declarePrefix("fes", "http://www.opengis.net/fes/2.0");

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        QName qName = new QName("http://www.opengis.net/wfs/2.0", "WFS_Capabilities", "wfs");
        encoder.encode(capabilities, qName, os);

        String xml = os.toString(StandardCharsets.UTF_8);

        return xml;
    }
}
