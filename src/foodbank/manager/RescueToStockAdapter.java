package foodbank.manager;

import foodbank.exceptions.InvalidStockDataException;
import foodbank.models.Category;
import foodbank.models.StockItem;
import foodrescue.FoodItem;
import foodrescue.FreshFood;
import foodrescue.PackagedFood;
import foodrescue.PreparedMeal;

/**
 *
 * @author egeme
 */
public class RescueToStockAdapter {

    public RescueToStockAdapter() {
    }

    public static Category categoryOf(FoodItem f) {
        if (f instanceof PreparedMeal) {
            return Category.PREPARED_MEAL;
        }
        if (f instanceof PackagedFood) {
            return Category.DRY_GOODS;
        }
        if (f instanceof FreshFood) {
            return categoryOfFoodGroup(((FreshFood) f).getFoodGroup());
        }
        return Category.DRY_GOODS;
    }

    private static Category categoryOfFoodGroup(String group) {
        if (group == null) {
            return Category.VEGETABLES;
        }
        String g = group.toLowerCase();
        if (g.contains("dairy") || g.contains("milk") || g.contains("cheese")) {
            return Category.DAIRY;
        }
        if (g.contains("meat") || g.contains("chicken") || g.contains("beef") || g.contains("fish")) {
            return Category.MEAT;
        }
        if (g.contains("bread") || g.contains("bakery")) {
            return Category.BAKERY;
        }
        return Category.VEGETABLES;
    }

    public static String toFoodBankDate(String date) throws InvalidStockDataException {
        String[] parts = date.split("/");
        if (parts.length != 3) {
            throw new InvalidStockDataException("Date must be dd/mm/yyyy: " + date);
        }
        try {
            int day = Integer.parseInt(parts[0].trim());
            int month = Integer.parseInt(parts[1].trim());
            int year = Integer.parseInt(parts[2].trim());
            return String.format("%04d-%02d-%02d", year, month, day);
        } catch (NumberFormatException e) {
            throw new InvalidStockDataException("Date must be dd/mm/yyyy: " + date);
        }
    }

    public static StockItem toStockItem(FoodItem f, String stockId, String storageType)
            throws InvalidStockDataException {
        return new StockItem(stockId, f.getName(), categoryOf(f).getLabel(),
                toFoodBankDate(f.getExpiryDate()), storageType, f.getQuantity());
    }
}
