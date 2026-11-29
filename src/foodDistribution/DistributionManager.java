/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodDistribution;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 *
 * @author romas
 */
public class DistributionManager{
    private ArrayList<Beneficiary> beneficiaries = new ArrayList<>();
    private ArrayList<FoodParcel> parcels = new ArrayList<>();
    private String fileName = "beneficiaries.txt";
    private int parcelCounter = 1;

    public DistributionManager(){
        loadFromFile();
    }

    public void addBeneficiary(Beneficiary b){
        beneficiaries.add(b);
    }

    public String displayAllBeneficiaries(){
        if (beneficiaries.isEmpty()){
            return "No beneficiaries registered.";
        }
        StringBuilder sb = new StringBuilder();
        for (Beneficiary b : beneficiaries){
            sb.append(b.displayDetails()).append("\n");
        }
        if (!parcels.isEmpty()){
            sb.append("\n--- Parcels ---\n");
            for (FoodParcel p : parcels){
                sb.append(p.displayDetails()).append("\n");
            }
        }
        return sb.toString();
    }

    public Beneficiary searchBeneficiary(String name){
        for (Beneficiary b : beneficiaries){
            if (b.getName().equalsIgnoreCase(name.trim())){
                return b;
            }
        }
        return null;
    }

    public Beneficiary findById(String id){
        for (Beneficiary b : beneficiaries){
            if (b.getBeneficiaryId().equalsIgnoreCase(id.trim())){
                return b;
            }
        }
        return null;
    }

    public boolean deleteBeneficiary(String beneficiaryId){
        Beneficiary b = findById(beneficiaryId);
        if (b == null){
            return false;
        }
        beneficiaries.remove(b);
        parcels.removeIf(p -> p.getBeneficiary() == b);
        return true;
    }

    public FoodParcel createParcel(String beneficiaryId, String deliveryDate){
        Beneficiary b = findById(beneficiaryId);
        if (b == null){
            return null;
        }
        FoodParcel parcel = new FoodParcel("P" + String.format("%03d", parcelCounter++), b, deliveryDate);
        parcels.add(parcel);
        return parcel;
    }

    public ArrayList<Beneficiary> filterByDiet(String diet){
        ArrayList<Beneficiary> result = new ArrayList<>();
        for (Beneficiary b : beneficiaries){
            if (b.getDietaryNeeds().equalsIgnoreCase(diet.trim())){
                result.add(b);
            }
        }
        return result;
    }

    public void saveToFile(){
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))){
            for (Beneficiary b : beneficiaries){
                out.println(b.toFileString());
            }
        } catch (IOException e){
            System.err.println("Could not save file: " + e.getMessage());
        }
    }

    public void loadFromFile(){
        File f = new File(fileName);
        if (!f.exists()){
            return;
        }
        beneficiaries.clear();
        try (BufferedReader in = new BufferedReader(new FileReader(f))){
            String line;
            while ((line = in.readLine()) != null){
                if (line.trim().isEmpty()){
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length < 8){
                    continue;
                }
                try {
                    switch (p[0]){
                        case "Family":{
                            Family fam = new Family(p[1], p[2], p[3], p[4], p[5], Integer.parseInt(p[6]));
                            fam.setNumberOfChildren(Integer.parseInt(p[7]));
                            beneficiaries.add(fam);
                            break;
                        }
                        case "Individual":{
                            Individual ind = new Individual(p[1], p[2], p[3], p[4], p[5], Integer.parseInt(p[6]));
                            ind.setLivesAlone(Boolean.parseBoolean(p[7]));
                            beneficiaries.add(ind);
                            break;
                        }
                        case "Shelter":{
                            Shelter sh = new Shelter(p[1], p[2], p[3], p[4], p[5], Integer.parseInt(p[6]));
                            sh.setContactPerson(p[7]);
                            beneficiaries.add(sh);
                            break;
                        }
                        default:
                            break;
                    }
                } catch (NumberFormatException ex) {
                    
                }
            }
        } catch (IOException e){
            System.err.println("Could not load file: " + e.getMessage());
        }
    }
}

