package lt.vgtu.fooddelivery.model;

/**
 * Vartotojų rolių enumeracija
 * Realizuoja reikalavimą #2: 4 tipai vartotojų
 */
public enum UserRole {
    ADMIN("Administratorius", "Pilnas prieigos lygis"),
    RESTAURANT_OWNER("Restorano savininkas", "Restorano valdymas"),
    CUSTOMER("Klientas", "Užsakymų kūrimas"),
    DRIVER("Vairuotojas", "Užsakymų pristatymas");
    
    private final String displayName;
    private final String description;
    
    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isAdmin() {
        return this == ADMIN;
    }
    
    public boolean canManageRestaurants() {
        return this == ADMIN || this == RESTAURANT_OWNER;
    }
    
    public boolean canPlaceOrders() {
        return this == CUSTOMER;
    }
    
    public boolean canDeliverOrders() {
        return this == DRIVER;
    }
}
