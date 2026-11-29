/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

/**
 *
 * @author romas
 */
public class Family extends Beneficiary{
    private int householdSize;
    private int numberOfChildren;

    public Family(String beneficiaryId, String name, String area, String phone,String dietaryNeeds, int householdSize){
        super(beneficiaryId, name, area, phone, dietaryNeeds);
        this.householdSize = householdSize;
    }

    public Family(String beneficiaryId, String name){
        super(beneficiaryId, name, "", "", "None");
        this.householdSize = 1;
    }

    public void setHouseholdSize(int householdSize){
        this.householdSize = householdSize;
    }
    public int getHouseholdSize(){
        return householdSize;
    }
    public int getNumberOfChildren(){
        return numberOfChildren;
    }
    public void setNumberOfChildren(int numberOfChildren){
        this.numberOfChildren = numberOfChildren; 
    }

    @Override
    public int calculateParcelSize(){
        return householdSize * 5;
    }

    @Override
    public String toFileString(){
        return baseFileString("Family") + "|" + householdSize + "|" + numberOfChildren;
    }

    @Override
    public String displayDetails(){
        return "[Family] " + super.displayDetails()
                + " | Household: " + householdSize
                + " | Parcel size: " + calculateParcelSize();
    }
}
