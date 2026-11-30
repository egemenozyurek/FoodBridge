/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodbank.models;

/**
 *
 * @author egeme
 */
public class StorageUnitFactory {

    public StorageUnitFactory() {
    }
    
    public static StorageUnit createUnit(String storageType, String unitId, String location){
        switch (storageType) {
            case "Chilled":
                return new Fridge(unitId, location);
            case "Frozen":
                return new Freezer(unitId, location);
            case "Ambient":
                return new DryStorage(unitId, location);
            default:
                throw new IllegalArgumentException("Unknown storage type: " + storageType);
        }
    }
    
}
