package com.aligur.ingrai.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.aligur.ingrai.models.UserProfile;
import java.util.Arrays;
import java.util.List;

public class SharedPrefsManager {
    private static final String PREFS_NAME = "user_profile_prefs";
    private static final String KEY_VEGAN = "vegan";
    private static final String KEY_GLUTEN_FREE = "gluten_free";
    private static final String KEY_SUGAR_FREE = "sugar_free";
    private static final String KEY_LACTOSE_INTOLERANT = "lactose_intolerant";
    private static final String KEY_ALLERGIES = "allergies";
    private static final String KEY_HEALTH_CONDITIONS = "health_conditions";
    private static final String KEY_TASTE_SENSITIVITIES = "taste_sensitivities";
    private static final String KEY_FREEFORM_NOTE = "freeform_note";

    public static void saveUserProfile(Context context, UserProfile profile) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_VEGAN, profile.isVegan());
        editor.putBoolean(KEY_GLUTEN_FREE, profile.isGlutenFree());
        editor.putBoolean(KEY_SUGAR_FREE, profile.isSugarFree());
        editor.putBoolean(KEY_LACTOSE_INTOLERANT, profile.isLactoseIntolerant());
        editor.putString(KEY_ALLERGIES, String.join(",", profile.getAllergies()));
        editor.putString(KEY_HEALTH_CONDITIONS, String.join(",", profile.getHealthConditions()));
        editor.putString(KEY_TASTE_SENSITIVITIES, String.join(",", profile.getTasteSensitivities()));
        editor.putString(KEY_FREEFORM_NOTE, profile.getFreeformNote());
        editor.apply();
    }

    public static UserProfile loadUserProfile(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean vegan = prefs.getBoolean(KEY_VEGAN, false);
        boolean glutenFree = prefs.getBoolean(KEY_GLUTEN_FREE, false);
        boolean sugarFree = prefs.getBoolean(KEY_SUGAR_FREE, false);
        boolean lactoseIntolerant = prefs.getBoolean(KEY_LACTOSE_INTOLERANT, false);
        String allergiesStr = prefs.getString(KEY_ALLERGIES, "");
        List<String> allergies = allergiesStr.isEmpty() ? new java.util.ArrayList<>() : Arrays.asList(allergiesStr.split(","));
        
        String healthConditionsStr = prefs.getString(KEY_HEALTH_CONDITIONS, "");
        List<String> healthConditions = healthConditionsStr.isEmpty() ? new java.util.ArrayList<>() : Arrays.asList(healthConditionsStr.split(","));
        
        String tasteSensitivitiesStr = prefs.getString(KEY_TASTE_SENSITIVITIES, "");
        List<String> tasteSensitivities = tasteSensitivitiesStr.isEmpty() ? new java.util.ArrayList<>() : Arrays.asList(tasteSensitivitiesStr.split(","));
        
        String freeformNote = prefs.getString(KEY_FREEFORM_NOTE, "");
        
        return new UserProfile(vegan, glutenFree, sugarFree, lactoseIntolerant, allergies, healthConditions, tasteSensitivities, freeformNote);
    }
} 