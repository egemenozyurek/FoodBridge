package foodrescue;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 *
 * @author Scott McKeon
 */
public class RescueManager {

    private ArrayList<FoodItem> foodItems = new ArrayList<>();
    private ArrayList<FoodProvider> providers = new ArrayList<>();
    private String fileName = "foodrescue_data.txt";

    public void addFoodItem(FoodItem item) {
        foodItems.add(item);
    }

    public void addProvider(FoodProvider provider) {
        providers.add(provider);
    }

    // looks through the list for an item with inputted id and returns null if there is no id found
    public FoodItem findItemById(String itemId) {
        for (FoodItem item : foodItems) {
            if (item.getItemId().equalsIgnoreCase(itemId)) {
                return item;
            }
        }
        return null;
    }

    //looks through the list for a provider with id user inputted
    public FoodProvider findProviderById(String providerId) {
        for (FoodProvider p : providers) {
            if (p.getProviderId().equalsIgnoreCase(providerId)) {
                return p;
            }
        }
        return null;
    }

    //creates the next provider id and goes up by 1 each time
    public String nextProviderId() {
        return String.valueOf(providers.size() + 1);
    }

    //this returns any item that has the inputted text in the name
    public ArrayList<FoodItem> searchItems(String text) {
        ArrayList<FoodItem> matches = new ArrayList<>();
        for (FoodItem item : foodItems) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                matches.add(item);
            }
        }
        return matches;
    }

    //this removes the item with whatever inputted id and returns null if there is none
    public boolean deleteItem(String itemId) {
        FoodItem item = findItemById(itemId);
        if (item == null) {
            return false;
        }
        foodItems.remove(item);
        return true;
    }

    public String displayAllItems() {
        return formatItems(foodItems);
    }

    //makes the text in the output box a bit neater
    public String formatItems(ArrayList<FoodItem> items) {
        if (items.isEmpty()) {
            return "No food items to show.";
        }
        String text = "";
        for (FoodItem item : items) {
            text = text + item.displayDetails() + "\n----------------------------\n";
        }
        return text;
    }

    public ArrayList<FoodItem> getFoodItems() {
        return foodItems;
    }

    public ArrayList<FoodProvider> getProviders() {
        return providers;
    }

    //this saves everything to the file
    public void saveToFile() throws IOException {
        PrintWriter out = new PrintWriter(fileName);
        out.println(providers.size());
        for (FoodProvider p : providers) {
            out.println(p.getProviderId());
            out.println(p.getProviderName());
            out.println(p.getProviderType());
            out.println(p.getAddress());
            out.println(p.getPhone());
        }
        out.println(foodItems.size());
        for (FoodItem item : foodItems) {
            String providerId = "";
            if (item.getProvider() != null) {
                providerId = item.getProvider().getProviderId();
            }
            out.println(item.getCategory());
            out.println(item.getItemId());
            out.println(item.getName());
            out.println(item.getQuantity());
            out.println(item.getExpiryDate());
            out.println(providerId);
            out.println(item.getExtraInfo());
            out.println(item.isUrgent());
        }
        out.close();
    }

    //this reads the file when the app starts up again 
    public void loadFromFile() throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        foodItems.clear();
        providers.clear();
        Scanner in = new Scanner(file);

        //the first line is how many providers there are
        int providerCount = Integer.parseInt(in.nextLine());
        for (int i = 0; i < providerCount; i++) {
            String id = in.nextLine();
            String name = in.nextLine();
            String type = in.nextLine();
            String address = in.nextLine();
            String phone = in.nextLine();
            providers.add(new FoodProvider(id, name, type, address, phone));
        }

        //shows how many food items there are
        int foodCount = Integer.parseInt(in.nextLine());
        for (int i = 0; i < foodCount; i++) {
            String category = in.nextLine();
            String id = in.nextLine();
            String name = in.nextLine();
            int quantity = Integer.parseInt(in.nextLine());
            String expiry = in.nextLine();
            String providerId = in.nextLine();
            String extra = in.nextLine();
            boolean urgent = Boolean.parseBoolean(in.nextLine());

            //the category says which type of food to make
            FoodItem item;
            if (category.equals("Prepared Meal")) {
                item = new PreparedMeal(id, name, quantity, expiry, extra);
            } else if (category.equals("Packaged Food")) {
                item = new PackagedFood(id, name, quantity, expiry, extra);
            } else {
                item = new FreshFood(id, name, quantity, expiry, extra);
            }
            item.setProvider(findProviderById(providerId));
            item.setUrgent(urgent);
            foodItems.add(item);
        }
        in.close();
    }
}
