package com.aligur.ingrai.models;

import java.util.List;
import java.util.ArrayList;

public class UserProfile {
    private boolean vegan;
    private boolean glutenFree;
    private boolean sugarFree;
    private boolean lactoseIntolerant;
    private List<String> allergies;
    private List<String> healthConditions;
    private List<String> tasteSensitivities;
    private String freeformNote;

    public UserProfile(boolean vegan, boolean glutenFree, boolean sugarFree, boolean lactoseIntolerant, List<String> allergies) {
        this.vegan = vegan;
        this.glutenFree = glutenFree;
        this.sugarFree = sugarFree;
        this.lactoseIntolerant = lactoseIntolerant;
        this.allergies = allergies;
        this.healthConditions = new ArrayList<>();
        this.tasteSensitivities = new ArrayList<>();
        this.freeformNote = "";
    }
    
    public UserProfile(boolean vegan, boolean glutenFree, boolean sugarFree, boolean lactoseIntolerant, 
                     List<String> allergies, List<String> healthConditions, List<String> tasteSensitivities, String freeformNote) {
        this.vegan = vegan;
        this.glutenFree = glutenFree;
        this.sugarFree = sugarFree;
        this.lactoseIntolerant = lactoseIntolerant;
        this.allergies = allergies;
        this.healthConditions = healthConditions;
        this.tasteSensitivities = tasteSensitivities;
        this.freeformNote = freeformNote;
    }

    public boolean isVegan() { return vegan; }
    public void setVegan(boolean vegan) { this.vegan = vegan; }

    public boolean isGlutenFree() { return glutenFree; }
    public void setGlutenFree(boolean glutenFree) { this.glutenFree = glutenFree; }

    public boolean isSugarFree() { return sugarFree; }
    public void setSugarFree(boolean sugarFree) { this.sugarFree = sugarFree; }

    public boolean isLactoseIntolerant() { return lactoseIntolerant; }
    public void setLactoseIntolerant(boolean lactoseIntolerant) { this.lactoseIntolerant = lactoseIntolerant; }

    public List<String> getAllergies() { return allergies; }
    public void setAllergies(List<String> allergies) { this.allergies = allergies; }
    
    public List<String> getHealthConditions() { return healthConditions; }
    public void setHealthConditions(List<String> healthConditions) { this.healthConditions = healthConditions; }
    
    public List<String> getTasteSensitivities() { return tasteSensitivities; }
    public void setTasteSensitivities(List<String> tasteSensitivities) { this.tasteSensitivities = tasteSensitivities; }
    
    public String getFreeformNote() { return freeformNote; }
    public void setFreeformNote(String freeformNote) { this.freeformNote = freeformNote; }
} 