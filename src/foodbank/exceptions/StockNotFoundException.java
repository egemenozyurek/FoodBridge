package foodbank.exceptions;

/**
 *
 * @author egeme
 */
public class StockNotFoundException extends FoodBankException {

    public StockNotFoundException(String stockId) {
        super("No stock item with ID " + stockId + ".");
    }

}
