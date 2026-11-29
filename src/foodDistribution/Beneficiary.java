/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

/**
 *
 * @author romas
 */
public abstract class Beneficiary implements Recipient{

    protected String beneficiaryId;
    protected String name;
    protected String area;
    protected String phone;
    protected String dietaryNeeds;

    public Beneficiary(){
        this("", "", "", "", "None");
    }

    public Beneficiary(String beneficiaryId, String name, String area, String phone, String dietaryNeeds){
        this.beneficiaryId = beneficiaryId;
        this.name = name;
        this.area = area;
        this.phone = phone;
        this.dietaryNeeds = dietaryNeeds;
    }

    public String getBeneficiaryId(){ 
        return beneficiaryId;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
    public String getArea(){
        return area; 
    }
    public void setArea(String area){
        this.area = area;
    }
    public String getPhone(){
        return phone;
    }
    public void setPhone(String phone){
        this.phone = phone;
    }

    @Override
    public String getDietaryNeeds(){
        return dietaryNeeds; 
    }
    public void setDietaryNeeds(String dietaryNeeds){
        this.dietaryNeeds = dietaryNeeds;
    }

    @Override
    public abstract int calculateParcelSize();

   
    public abstract String toFileString();

    public String displayDetails(){
        return "ID: " + beneficiaryId
                + " | Name: " + name
                + " | Area: " + area
                + " | Phone: " + phone
                + " | Diet: " + dietaryNeeds;
    }

    protected String baseFileString(String type){
        return (type + "|" + beneficiaryId + "|" + name + "|" + area + "|" + phone + "|" + dietaryNeeds);
    }
}
