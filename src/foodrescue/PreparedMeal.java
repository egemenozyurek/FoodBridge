package foodrescue;

/**
 * @author Scott McKeon
 */
public class PreparedMeal extends FoodItem {

    private String allergens;

    public PreparedMeal(String itemId, String name, int quantity, String expiryDate, String allergens) {
        super(itemId, name, quantity, expiryDate);
        this.allergens = allergens;
    }

    public String getAllergens() {
        return allergens;
    }

    public void setAllergens(String allergens) {
        this.allergens = allergens;
    }

    @Override
    public String getCategory() {
        return "Prepared Meal";
    }

    @Override
    public String getExtraInfo() {
        return allergens;
    }

    //this adds the category and allergens to the details from FoodItem
    @Override
    public String displayDetails() {
        return super.displayDetails() + "\nCategory: " + getCategory() + "\nAllergens: " + allergens;
    }
}
