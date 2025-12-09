package lt.vgtu.fooddelivery.model;

public enum DishCategory {
    APPETIZER("Užkandis"),
    MAIN_COURSE("Pagrindinis patiekalas"),
    DESSERT("Desertas"),
    DRINK("Gėrimas"),
    SIDE_DISH("Garnyras");
    
    private final String displayName;
    
    DishCategory(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}
