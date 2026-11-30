/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

/**
 *
 * @author romas
 */
public class FoodParcel{
    private String parcelId;
    private Beneficiary beneficiary;
    private int numberOfItems;
    private String deliveryDate;
    private boolean isDelivered;

    public FoodParcel(String parcelId, Beneficiary beneficiary, String deliveryDate){
        this.parcelId = parcelId;
        this.beneficiary = beneficiary;
        this.deliveryDate = deliveryDate;
        this.numberOfItems = beneficiary.calculateParcelSize();
        this.isDelivered = false;
    }

    public String getParcelId(){
        return parcelId;
    }
    public Beneficiary getBeneficiary(){
        return beneficiary;
    }
    public int getNumberOfItems(){
        return numberOfItems;
    }
    public void setDeliveryDate(String deliveryDate){
        this.deliveryDate = deliveryDate;
    }
    public String getDeliveryDate(){
        return deliveryDate;
    }
    public void markDelivered(){
        this.isDelivered = true;
    }
    public boolean isDelivered(){
        return isDelivered;
    }

    public String displayDetails(){
        return "Parcel " + parcelId
                + " | For: " + beneficiary.getName() + " (" + beneficiary.getBeneficiaryId() + ")"
                + " | Items: " + numberOfItems
                + " | Delivery: " + deliveryDate
                + " | Delivered: " + (isDelivered ? "yes" : "no");//tooked from W3Schools
    }
}
