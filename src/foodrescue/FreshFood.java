package foodrescue;

/**
 *
 * @author Scott McKeon
 */
public class FreshFood extends FoodItem {

    private String foodGroup;   // food group being diary, bread, fruit eg..

    public FreshFood(String itemId, String name, int quantity, String expiryDate, String foodGroup) {
        super(itemId, name, quantity, expiryDate);
        this.foodGroup = foodGroup;
    }

    public String getFoodGroup() {
        return foodGroup;
    }

    public void setFoodGroup(String foodGroup) {
        this.foodGroup = foodGroup;
    }

    @Override
    public String getCategory() {
        return "Fresh Food";
    }

    @Override
    public String getExtraInfo() {
        return foodGroup;
    }

    //this adds the category and food group to the details from FoodItem
    @Override
    public String displayDetails() {
        return super.displayDetails() + "\nCategory: " + getCategory() + " (" + foodGroup + ")";
    }
}
