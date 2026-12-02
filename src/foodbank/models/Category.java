package foodbank.models;

/**
 *
 * @author egeme
 */
public enum Category {
    DAIRY("Dairy", "Chilled"),
    MEAT("Meat", "Chilled", "Frozen"),
    VEGETABLES("Vegetables", "Chilled", "Frozen", "Ambient"),
    BAKERY("Bakery", "Ambient", "Frozen"),
    TINNED("Tinned", "Ambient"),
    PREPARED_MEAL("Prepared meal", "Chilled", "Frozen"),
    DRY_GOODS("Dry goods", "Ambient");
    
    private final String label;
    
    private final String[] allowedStorageTypes;

    Category(String label, String... allowedStorageTypes) {
        this.label = label;
        this.allowedStorageTypes = allowedStorageTypes;
    }

    public String getLabel() {
        return label;
    }

    public String[] getAllowedStorageTypes() {
        return allowedStorageTypes.clone();
    }
    
    public boolean allows(String storageType){
        for(String type : allowedStorageTypes){
            if (type.equalsIgnoreCase(storageType)) {
                return true;
            }
        }
        
        return false;
    }
    
    public static Category fromLabel(String label){
        for (Category c : values()) {
            if (c.label.equalsIgnoreCase(label)) {
                return c;
            }
        }
        return null;
    }
}
