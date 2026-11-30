package foodbank.exceptions;

/**
 *
 * @author egeme
 */
public class DuplicateStockIdException extends FoodBankException {

    public DuplicateStockIdException(String stockId) {
        super("Stocx ID: " + stockId + " already exists. Please use a different ID.");
    }
    
}
