package foodbank.exceptions;

import foodbank.models.StockItem;

/**
 *
 * @author egeme
 */
public class NoStorageSpaceException extends FoodBankException{
    public NoStorageSpaceException(StockItem item) {
        super("No suitable storage space for " + item.getQuantity() + " "
                + item.getStorageType() + " item(s)");
    }
}
