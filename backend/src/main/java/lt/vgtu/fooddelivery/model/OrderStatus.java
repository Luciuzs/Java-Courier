package lt.vgtu.fooddelivery.model;

public enum OrderStatus {
    PENDING("Laukiama patvirtinimo"),
    CONFIRMED("Patvirtintas"),
    PREPARING("Ruošiamas"),
    READY_FOR_PICKUP("Paruoštas"),
    PICKED_UP("Vairuotojas paėmė"),
    IN_DELIVERY("Pristatomast"),
    COMPLETED("Užbaigtas"),
    CANCELLED("Atšauktas");
    
    private final String displayName;
    
    OrderStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
