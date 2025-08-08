package com.aligur.ingrai.utils;

import com.aligur.ingrai.models.UserProfile;
import java.util.List;

public class ProfileSummaryHelper {
    
    public static String generateProfileSummary(UserProfile profile) {
        StringBuilder summary = new StringBuilder();
        
        // Dietary preferences
        List<String> preferences = new java.util.ArrayList<>();
        if (profile.isVegan()) preferences.add("Vegan");
        if (profile.isGlutenFree()) preferences.add("Gluten-Free");
        if (profile.isSugarFree()) preferences.add("Sugar-Free");
        if (profile.isLactoseIntolerant()) preferences.add("Lactose-Free");
        
        if (!preferences.isEmpty()) {
            summary.append("✅ ").append(String.join(", ", preferences)).append("\n");
        }
        
        // Health conditions
        List<String> healthConditions = profile.getHealthConditions();
        if (healthConditions != null && !healthConditions.isEmpty()) {
            summary.append("⚠️ ").append(String.join(", ", healthConditions)).append("\n");
        }
        
        // Allergies
        List<String> allergies = profile.getAllergies();
        if (allergies != null && !allergies.isEmpty()) {
            summary.append("❌ Avoids: ").append(String.join(", ", allergies)).append("\n");
        }
        
        // Taste sensitivities
        List<String> sensitivities = profile.getTasteSensitivities();
        if (sensitivities != null && !sensitivities.isEmpty()) {
            summary.append("🚫 Sensitive to: ").append(String.join(", ", sensitivities)).append("\n");
        }
        
        // Freeform note
        String note = profile.getFreeformNote();
        if (note != null && !note.trim().isEmpty()) {
            summary.append("📝 ").append(note);
        }
        
        return summary.toString().trim();
    }
    
    public static boolean hasAnyPreferences(UserProfile profile) {
        return profile.isVegan() || 
               profile.isGlutenFree() || 
               profile.isSugarFree() || 
               profile.isLactoseIntolerant() ||
               (profile.getAllergies() != null && !profile.getAllergies().isEmpty()) ||
               (profile.getHealthConditions() != null && !profile.getHealthConditions().isEmpty()) ||
               (profile.getTasteSensitivities() != null && !profile.getTasteSensitivities().isEmpty());
    }
} 