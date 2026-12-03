/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodbank.manager;

import foodbank.exceptions.DuplicateStockIdException;
import foodbank.exceptions.FoodBankException;
import foodbank.exceptions.InsufficientStockException;
import foodbank.exceptions.NoStorageSpaceException;
import foodbank.exceptions.StockNotFoundException;
import foodbank.models.Category;
import foodbank.models.Diet;
import foodbank.models.StockItem;
import foodbank.models.StorageUnit;
import foodbank.models.StorageUnitFactory;
import foodbridge.FileStorable;
import foodrescue.FoodItem;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;

/**
 *
 * @author egeme
 */
public class InventoryManager implements FileStorable{
    
    private ArrayList<StorageUnit> storageUnits;
    private final int lowStockThreshold;
    private static final String FILE_NAME = "foodbank.dat";
    private static InventoryManager instance;

    public InventoryManager() {
        storageUnits = new ArrayList<>();
        lowStockThreshold = 10;
        
        loadFromFile();
        
        if (storageUnits.isEmpty()) {
            addStorageUnit(StorageUnitFactory.createUnit("Chilled", "FR1", "Back room"));
            addStorageUnit(StorageUnitFactory.createUnit("Frozen", "FZ1", "Back room"));
            addStorageUnit(StorageUnitFactory.createUnit("Ambient", "DR1", "Main hall"));
        }
    }
    
    public static InventoryManager getInstance(){
        if (instance == null) {
            instance = new InventoryManager();
        }
        
        return instance;
    }
    
    private String nextRescueId() {
        int n = 1;
        while(stockIdExists("R" + n)){
            n++;
        }
        return "R" + n;
    }
    
    public StockItem addRescueFood(FoodItem f) throws FoodBankException {
        String id = nextRescueId();
        NoStorageSpaceException lastError = null;
        
        for (String type : RescueToStockAdapter.categoryOf(f).getAllowedStorageTypes()) {
            try{
                StockItem item = RescueToStockAdapter.toStockItem(f, id, type);
                addStock(item);
                return item;
            } catch (NoStorageSpaceException e) {
                lastError = e;
            }
        }
        throw lastError;
    }
    
    public final void addStorageUnit(StorageUnit unit){
        storageUnits.add(unit);
    }
    
    public void addStock(StockItem item) throws DuplicateStockIdException, NoStorageSpaceException{
        
        if (stockIdExists(item.getStockId())) {
            throw new DuplicateStockIdException(item.getStockId());
        }
        
        for (StorageUnit unit : storageUnits) {
            if (unit.addStock(item)) {
                return;
            }
        }
        
        throw new NoStorageSpaceException(item);
    }
    
    public boolean stockIdExists(String stockId){
        for (StorageUnit unit : storageUnits) {
            for (StockItem item : unit.getStockItems()) {
                if (item.getStockId().equalsIgnoreCase(stockId.trim())) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public String displayAllStock() {
        StringBuilder sb = new StringBuilder();
        int total = 0;
        
        for (StorageUnit unit : storageUnits) {
            sb.append(unit.displayDetails()).append("\n");
            
            if (unit.getStockItems().isEmpty()) {
                sb.append("  (empty)\n");
            }
            for (StockItem item : unit.getStockItems()) {
                sb.append("  ").append(item.displayDetails());
                if (item.isExpired()) {
                    sb.append("  <-- Expired");
                }
                sb.append("\n");
                total++;
            }
            sb.append("\n");
        }
        sb.append(total).append("  item(s) in stock");
        return sb.toString();
    }
    
    public StockItem searchStock(String name){
        String target = name.trim().toLowerCase();
        
        for (StorageUnit unit : storageUnits) {
            for (StockItem item : unit.getStockItems()) {
                if (item.getName().toLowerCase().contains(target)) {
                    return item;
                }
            }
        }
        return null;
    }
    
    public void deleteStock(String stockId) throws StockNotFoundException {
        Iterator<StorageUnit> unitIt = storageUnits.iterator();
        while(unitIt.hasNext()){
            Iterator<StockItem> itemIt = unitIt.next().getStockItems().iterator();
            while(itemIt.hasNext()) {
                if (itemIt.next().getStockId().equalsIgnoreCase(stockId)) {
                    itemIt.remove();
                    return;
                }
            }
        }
        throw new StockNotFoundException(stockId);
    }
    
    public ArrayList<StockItem> removeExpiredStock(){
        ArrayList<StockItem> removed = new ArrayList<>();
        
        Iterator<StorageUnit> unitIt = storageUnits.iterator();
        while(unitIt.hasNext()){
            Iterator<StockItem> itemIt = unitIt.next().getStockItems().iterator();
            while(itemIt.hasNext()){
                StockItem item = itemIt.next();
                if (item.isExpired()) {
                    itemIt.remove();
                    removed.add(item);
                }
            }
        }
        return removed;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }
    
    public ArrayList<StockItem> takeForParcel(int units, String diet) throws FoodBankException{
        ArrayList<StockItem> candidates = new ArrayList<>();
        for(StorageUnit unit : storageUnits) {
            for (StockItem item : unit.getStockItems()) {
                if (!item.isExpired() && dietAllows(diet,item.getCategory())) {
                    candidates.add(item);
                }
            }
        }
        
        candidates.sort(Comparator.comparing(StockItem::getExpiryDate));
        
        ArrayList<StockItem> parcel = new ArrayList<>();
        int needed = units;
        for(StockItem item : candidates) {
            if (needed == 0) {
                break;
            }
            int take = Math.min(item.getQuantity(), needed);
            parcel.add(new StockItem(item.getStockId(), item.getName(), item.getCategory(),
                item.getExpiryDate(), item.getStorageType(), take));
            item.reduceQuantity(take);
            needed -= take;
        }
        
        for(StorageUnit unit : storageUnits) {
            Iterator<StockItem> it = unit.getStockItems().iterator();
            while(it.hasNext()) {
                if (it.next().getQuantity() == 0) {
                    it.remove();
                }
            }
        }
        
        if (parcel.isEmpty()) {
            throw new InsufficientStockException("No suitable stock for a " + diet + " parcel.");
        }
        
        return parcel;
    }
    
    private boolean dietAllows(String diet, String category) {
        Diet d = Diet.fromLabel(diet);
        Category c = Category.fromLabel(category);
        return d == null || c == null || d.allows(c);
    }
    
    public ArrayList<StockItem> getLowStockItems() {
        ArrayList<StockItem> low = new ArrayList<>();
        
        for (StorageUnit unit : storageUnits) {
            for(StockItem item : unit.getStockItems()){
                if (item.isLowStock(lowStockThreshold)) {
                    low.add(item);
                }
            }
        }
        return low;
    }

    @Override
    public void saveToFile() {
        try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(storageUnits);
        } catch (IOException e) {
            System.out.println("Could not save " + FILE_NAME + ": " + e.getMessage());
        }
    }

    @Override
    public void loadFromFile() {
        File file = new File(FILE_NAME);
        
        if (!file.exists()) {
            return;
        }
        
        try(ObjectInputStream in = new ObjectInputStream( new FileInputStream(file))){
            storageUnits = (ArrayList<StorageUnit>) in.readObject();
        } catch(IOException | ClassNotFoundException e) {
            System.out.println("Could not load " + FILE_NAME + ": " + e.getMessage());
            storageUnits = new ArrayList<>();
        }
    }
    
}
