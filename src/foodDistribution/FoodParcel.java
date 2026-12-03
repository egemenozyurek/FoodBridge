/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

import foodbank.models.StockItem;
import java.util.ArrayList;

/**
 *
 * @author romas
 */
public class FoodParcel {

    private String parcelId;
    private Beneficiary beneficiary;
    private int numberOfItems;
    private String deliveryDate;
    private boolean isDelivered;

    private ArrayList<StockItem> items = new ArrayList<>();

    public FoodParcel(String parcelId, Beneficiary beneficiary, String deliveryDate) {
        this.parcelId = parcelId;
        this.beneficiary = beneficiary;
        this.deliveryDate = deliveryDate;
        this.numberOfItems = beneficiary.calculateParcelSize();
        this.isDelivered = false;
    }

    public String getParcelId() {
        return parcelId;
    }

    public Beneficiary getBeneficiary() {
        return beneficiary;
    }

    public int getNumberOfItems() {
        return numberOfItems;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void markDelivered() {
        this.isDelivered = true;
    }

    public boolean isDelivered() {
        return isDelivered;
    }

    public ArrayList<StockItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<StockItem> items) {
        this.items = items;
    }

    public String displayDetails() {
        String text = "Parcel " + parcelId
                + " | For: " + beneficiary.getName() + " (" + beneficiary.getBeneficiaryId() + ")"
                + " | Items: " + numberOfItems
                + " | Delivery: " + deliveryDate
                + " | Delivered: " + (isDelivered ? "yes" : "no");//tooked from W3Schools
        for (StockItem item : items) {
            text += "\n   " + item.getQuantity() + " x " + item.getName()
                    + " (exp " + item.getExpiryDate() + ")";
        }
        return text;//tooked from W3Schools
    }
}
