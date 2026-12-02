package foodrescue;

/**
 *
 * @author Scott McKeon
 */
public class FoodItem implements Perishable {

    protected String itemId;
    protected String name;
    protected int quantity;
    protected String expiryDate;
    protected FoodProvider provider;
    protected boolean urgent;         // user can click this box to say it's expiring soon

    //this creates a food item
    public FoodItem(String itemId, String name, int quantity, String expiryDate) {
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public FoodProvider getProvider() {
        return provider;
    }

    public void setProvider(FoodProvider provider) {
        this.provider = provider;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    @Override
    public boolean isUrgent() {
        return urgent;
    }

    public String getCategory() {
        return "Food";
    }

    public String getExtraInfo() {
        return "";
    }

    //returns all info about the food item
    public String displayDetails() {
        String providerName = "Unknown";
        if (provider != null) {
            providerName = provider.getProviderName();
        }
        String text = "Item ID: " + itemId + "\nName: " + name + "\nQuantity: " + quantity + "\nExpiry: " + expiryDate;
        if (urgent) {
            text = text + "\nURGENT EXPIRING SOON";
        }
        return text + "\nProvider: " + providerName;
    }

    @Override
    public String toString() {
        return name + " (" + itemId + ")";
    }
}
