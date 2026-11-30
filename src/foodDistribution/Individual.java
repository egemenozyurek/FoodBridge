/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

/**
 *
 * @author romas
 */
public class Individual extends Beneficiary{
    private int age;
    private boolean livesAlone;

    public Individual(String beneficiaryId, String name, String area, String phone,String dietaryNeeds, int age){
        super(beneficiaryId, name, area, phone, dietaryNeeds);
        this.age = age;
        this.livesAlone = true;
    }
    public Individual(String beneficiaryId, String name){
        super(beneficiaryId, name, "", "", "None");
    }
    public void setAge(int age){
        this.age = age;
    }
    public int getAge(){
        return age;
    }
    public boolean isLivesAlone(){
        return livesAlone;
    }
    public void setLivesAlone(boolean livesAlone){
        this.livesAlone = livesAlone;
    }
    @Override
    public int calculateParcelSize(){
        return age >= 65 ? 7 : 5; // tooked from W3Schools
    }
    @Override
    public String toFileString(){
        return baseFileString("Individual") + "|" + age + "|" + livesAlone;
    }
    @Override
    public String displayDetails(){
        return "[Individual] " + super.displayDetails()
                + " | Age: " + age
                + " | Parcel size: " + calculateParcelSize();
    }
}
