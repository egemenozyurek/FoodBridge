package foodbank.models;

/**
 *
 * @author egeme
 */
public enum Diet {
    None("None"),
    Halal("Halal",Category.MEAT, Category.PREPARED_MEAL),
    Vegetarian("Vegetarian", Category.MEAT, Category.PREPARED_MEAL),
    Gluten_Free("Gluten-Free", Category.BAKERY,Category.DRY_GOODS, Category.PREPARED_MEAL);
    
    private final String label;
    private final Category[] excluded;
    
    Diet(String label, Category... excluded) {
        this.label = label;
        this.excluded = excluded;
    }

    public String getLabel() {
        return label;
    }
    
    public boolean allows(Category category) {
        for (Category c : excluded) {
            if (c == category) {
                return false;
            }
        }
        return true;
    }
    
    public static Diet fromLabel(String label){
        for (Diet d : values()){
            if (d.label.equalsIgnoreCase(label)) {
                return d;
            }
        }
        return null;
    }
}
