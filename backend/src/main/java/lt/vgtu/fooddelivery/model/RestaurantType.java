package lt.vgtu.fooddelivery.model;

public enum RestaurantType {
    ITALIAN("Itališkas"),
    CHINESE("Kiniškas"),
    JAPANESE("Japoniškas"),
    FAST_FOOD("Greitas maistas"),
    CAFE("Kavinė"),
    PIZZA("Picerija"),
    VEGETARIAN("Vegetariškas"),
    OTHER("Kita");
    
    private final String displayName;
    
    RestaurantType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
