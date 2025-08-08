package com.aligur.ingrai.utils;

import com.aligur.ingrai.models.UserProfile;
import java.util.ArrayList;
import java.util.List;
import android.util.Log;

public class PromptBuilder {
    private static final String TAG = "PromptBuilder";
    
    public static String buildPrompt(UserProfile profile) {
        long startTime = System.currentTimeMillis();
        Log.d(TAG, "=== BUILDING GEMINI PROMPT ===");
        Log.d(TAG, "User profile received:");
        Log.d(TAG, "  Vegan: " + profile.isVegan());
        Log.d(TAG, "  Gluten Free: " + profile.isGlutenFree());
        Log.d(TAG, "  Sugar Free: " + profile.isSugarFree());
        Log.d(TAG, "  Lactose Intolerant: " + profile.isLactoseIntolerant());
        Log.d(TAG, "  Allergies: " + profile.getAllergies());
        
        List<String> prefs = new ArrayList<>();
        if (profile.isVegan()) prefs.add("vegan");
        if (profile.isGlutenFree()) prefs.add("gluten free");
        if (profile.isSugarFree()) prefs.add("sugar free");
        if (profile.isLactoseIntolerant()) prefs.add("lactose intolerant");
        // Add more preferences as needed

        Log.d(TAG, "Dietary preferences identified: " + prefs);

        StringBuilder sb = new StringBuilder("The user has the following dietary restrictions:\n");
        if (!prefs.isEmpty()) {
            for (String pref : prefs) {
                sb.append("- ").append(pref).append("\n");
                Log.d(TAG, "  Added preference: " + pref);
            }
        } else {
            sb.append("- omnivore (no specific preferences)\n");
            Log.d(TAG, "  No specific preferences, using omnivore");
        }

        List<String> allergies = profile.getAllergies();
        if (allergies != null && !allergies.isEmpty()) {
            sb.append("Additionally, the user has allergies to:\n");
            Log.d(TAG, "Processing allergies: " + allergies);
            for (String allergy : allergies) {
                sb.append("- ").append(allergy).append("\n");
                Log.d(TAG, "  Added allergy: " + allergy);
            }
        } else {
            Log.d(TAG, "No allergies specified");
        }

        Log.d(TAG, "Building JSON instruction section...");
        sb.append("\nFrom the image, extract the list of ingredients. For each ingredient, return a JSON object with:\n");
        sb.append("- \"name\": ingredient name (string)\n");
        sb.append("- \"explanation\": plain explanation of what it is (string)\n");
        sb.append("- \"warningLevel\": either \"SUITABLE\" or \"AVOID\" based on the restrictions above\n\n");
        sb.append("Return the response as a pure JSON object, in this format:\n\n");
        sb.append("{\n");
        sb.append("  \"ingredients\": [\n");
        sb.append("    {\n");
        sb.append("      \"name\": \"Milk Powder\",\n");
        sb.append("      \"explanation\": \"Made from dried cow's milk. Contains lactose.\",\n");
        sb.append("      \"warningLevel\": \"AVOID\"\n");
        sb.append("    },\n");
        sb.append("    {\n");
        sb.append("      \"name\": \"Rice Flour\",\n");
        sb.append("      \"explanation\": \"A gluten-free flour made from rice.\",\n");
        sb.append("      \"warningLevel\": \"SUITABLE\"\n");
        sb.append("    }\n");
        sb.append("  ]\n");
        sb.append("}\n\n");
        sb.append("Do not include any explanations or text outside the JSON.\n");

        String finalPrompt = sb.toString();
        long endTime = System.currentTimeMillis();
        
        Log.d(TAG, "=== PROMPT BUILDING COMPLETE ===");
        Log.d(TAG, "Prompt building time: " + (endTime - startTime) + "ms");
        Log.d(TAG, "Final prompt length: " + finalPrompt.length() + " characters");
        Log.d(TAG, "Final prompt:\n" + finalPrompt);

        return finalPrompt;
    }
}
