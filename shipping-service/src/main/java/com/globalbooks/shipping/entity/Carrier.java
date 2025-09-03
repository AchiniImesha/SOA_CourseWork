package com.globalbooks.shipping.entity;

/**
 * Carrier Enum - Defines the available shipping carriers
 * 
 * This enum represents the shipping carriers that GlobalBooks
 * partners with for delivery services across different regions.
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
public enum Carrier {
    
    /**
     * United States Postal Service
     */
    USPS("USPS", "United States Postal Service", "US", "https://tools.usps.com/go/TrackConfirmAction"),
    
    /**
     * Federal Express
     */
    FEDEX("FedEx", "Federal Express", "US", "https://www.fedex.com/fedextrack"),
    
    /**
     * United Parcel Service
     */
    UPS("UPS", "United Parcel Service", "US", "https://www.ups.com/track"),
    
    /**
     * DHL Express
     */
    DHL("DHL", "DHL Express", "Global", "https://www.dhl.com/en/express/tracking.html"),
    
    /**
     * Royal Mail (United Kingdom)
     */
    ROYAL_MAIL("Royal Mail", "Royal Mail Group", "UK", "https://www.royalmail.com/track-your-item"),
    
    /**
     * Deutsche Post (Germany)
     */
    DEUTSCHE_POST("Deutsche Post", "Deutsche Post AG", "DE", "https://www.deutschepost.de/sendung/simpleQuery.html"),
    
    /**
     * La Poste (France)
     */
    LA_POSTE("La Poste", "La Poste Group", "FR", "https://www.laposte.fr/outils/suivre-vos-envois"),
    
    /**
     * PostNL (Netherlands)
     */
    POSTNL("PostNL", "PostNL", "NL", "https://www.postnl.nl/tracktrace/"),
    
    /**
     * Canada Post
     */
    CANADA_POST("Canada Post", "Canada Post Corporation", "CA", "https://www.canadapost-postescanada.ca/track-reperage/"),
    
    /**
     * Australia Post
     */
    AUSTRALIA_POST("Australia Post", "Australia Post", "AU", "https://auspost.com.au/mypost/track/"),
    
    /**
     * Japan Post
     */
    JAPAN_POST("Japan Post", "Japan Post Group", "JP", "https://tracking.post.japanpost.jp/"),
    
    /**
     * China Post
     */
    CHINA_POST("China Post", "China Post Group", "CN", "http://www.chinapost.com.cn/english/"),
    
    /**
     * India Post
     */
    INDIA_POST("India Post", "India Post", "IN", "https://www.indiapost.gov.in/VAS/Pages/TrackConsignment.aspx"),
    
    /**
     * Brazil Post
     */
    BRAZIL_POST("Brazil Post", "Correios", "BR", "https://rastreamento.correios.com.br/"),
    
    /**
     * Mexico Post
     */
    MEXICO_POST("Mexico Post", "Correos de México", "MX", "https://www.correosdemexico.gob.mx/SSLServicios/ConsultaTracking/"),
    
    /**
     * Local Delivery Service
     */
    LOCAL_DELIVERY("Local Delivery", "Local Delivery Service", "Local", null);
    
    private final String code;
    private final String fullName;
    private final String region;
    private final String trackingUrl;
    
    Carrier(String code, String fullName, String region, String trackingUrl) {
        this.code = code;
        this.fullName = fullName;
        this.region = region;
        this.trackingUrl = trackingUrl;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public String getRegion() {
        return region;
    }
    
    public String getTrackingUrl() {
        return trackingUrl;
    }
    
    /**
     * Check if the carrier is available in the specified region
     * @param region the region to check
     * @return true if the carrier operates in the region
     */
    public boolean isAvailableInRegion(String region) {
        return "Global".equals(this.region) || this.region.equals(region);
    }
    
    /**
     * Check if the carrier provides international shipping
     * @return true if the carrier offers international services
     */
    public boolean isInternational() {
        return "Global".equals(this.region) || 
               "US".equals(this.region) || 
               "UK".equals(this.region) || 
               "DE".equals(this.region);
    }
    
    /**
     * Get carriers available in a specific region
     * @param region the region to filter by
     * @return array of carriers available in the region
     */
    public static Carrier[] getCarriersByRegion(String region) {
        return java.util.Arrays.stream(values())
                .filter(carrier -> carrier.isAvailableInRegion(region))
                .toArray(Carrier[]::new);
    }
    
    @Override
    public String toString() {
        return code;
    }
} 