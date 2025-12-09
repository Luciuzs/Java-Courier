package lt.vgtu.fooddelivery.model;

public enum PaymentMethod {
    CASH("Grynieji"),
    CARD("Kortelė"),
    MOBILE_PAYMENT("Mobilus mokėjimas");
    
    private final String displayName;
    
    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
