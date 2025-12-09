package lt.vgtu.fooddelivery.model;

public enum MembershipLevel {
    BRONZE("Bronza", 0, 100),
    SILVER("Sidabras", 100, 500),
    GOLD("Auksas", 500, 1000),
    PLATINUM("Platina", 1000, Integer.MAX_VALUE);
    
    private final String displayName;
    private final int minPoints;
    private final int maxPoints;
    
    MembershipLevel(String displayName, int minPoints, int maxPoints) {
        this.displayName = displayName;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
    }
    
    public String getDisplayName() { return displayName; }
    public int getMinPoints() { return minPoints; }
    public int getMaxPoints() { return maxPoints; }
    
    public static MembershipLevel fromPoints(int points) {
        for (MembershipLevel level : values()) {
            if (points >= level.minPoints && points < level.maxPoints) {
                return level;
            }
        }
        return BRONZE;
    }
}
