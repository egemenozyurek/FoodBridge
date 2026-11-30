/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

/**
 *
 * @author romas
 */
public class Shelter extends Beneficiary{
    private int capacity;
    private String contactPerson;

    public Shelter(String beneficiaryId, String name, String area, String phone,String dietaryNeeds, int capacity) {
        super(beneficiaryId, name, area, phone, dietaryNeeds);
        this.capacity = capacity;
        this.contactPerson = "";
    }
    public Shelter(String beneficiaryId, String name){
        super(beneficiaryId, name, "", "", "None");
    }
    public void setCapacity(int capacity){ 
        this.capacity = capacity;
    }
    public int getCapacity(){ 
        return capacity; 
    }
    public String getContactPerson(){
        return contactPerson;
    }
    public void setContactPerson(String contactPerson){
        this.contactPerson = contactPerson; 
    }
    @Override
    public int calculateParcelSize(){
        return capacity * 3;
    }
    @Override
    public String toFileString(){
        return baseFileString("Shelter") + "|" + capacity + "|" + contactPerson;
    }
    @Override
    public String displayDetails(){
        return "[Shelter] " + super.displayDetails()
                + " | Capacity: " + capacity
                + " | Parcel size: " + calculateParcelSize();
    }
}
