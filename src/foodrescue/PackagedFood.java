package foodrescue;

/**
 *
 * @author Scott McKeon
 */
public class PackagedFood extends FoodItem {

    private String brand;

    public PackagedFood(String itemId, String name, int quantity, String expiryDate, String brand) {
        super(itemId, name, quantity, expiryDate);
        this.brand = brand;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    @Override
    public String getCategory() {
        return "Packaged Food";
    }

    @Override
    public String getExtraInfo() {
        return brand;
    }

    //this adds the category and brand to the details from FoodItem
    @Override
    public String displayDetails() {
        return super.displayDetails() + "\nCategory: " + getCategory() + "\nBrand: " + brand;
    }
}
