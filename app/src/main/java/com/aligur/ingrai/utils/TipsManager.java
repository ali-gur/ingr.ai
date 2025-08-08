package com.aligur.ingrai.utils;

import com.aligur.ingrai.models.DailyTip;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TipsManager {
    private static final List<DailyTip> tips = new ArrayList<>();
    private static final Random random = new Random();
    
    static {
        initializeTips();
    }
    
    private static void initializeTips() {
        tips.add(new DailyTip(
            "MSG Sensitivity",
            "E621 (MSG) enhances flavor but may cause headaches in sensitive individuals.",
            "Additives",
            "⚠️"
        ));
        
        tips.add(new DailyTip(
            "Hidden Gluten",
            "Watch out for 'modified food starch' - it often contains gluten unless specifically labeled gluten-free.",
            "Allergies",
            "🌾"
        ));
        
        tips.add(new DailyTip(
            "Sugar Alternatives",
            "Artificial sweeteners like aspartame may affect gut bacteria. Consider natural alternatives like stevia.",
            "Sweeteners",
            "🍯"
        ));
        
        tips.add(new DailyTip(
            "Lactose in Unexpected Places",
            "Processed meats and bread often contain lactose as a preservative or flavor enhancer.",
            "Allergies",
            "🥛"
        ));
        
        tips.add(new DailyTip(
            "Natural vs Artificial Colors",
            "Red 40 and Yellow 5 are artificial colors linked to hyperactivity in children.",
            "Additives",
            "🎨"
        ));
        
        tips.add(new DailyTip(
            "Sodium Content",
            "A product with more than 400mg sodium per serving is considered high in sodium.",
            "Nutrition",
            "🧂"
        ));
        
        tips.add(new DailyTip(
            "Trans Fats",
            "Look for 'partially hydrogenated oils' - these are trans fats that should be avoided.",
            "Fats",
            "🛢️"
        ));
        
        tips.add(new DailyTip(
            "Organic Labels",
            "Products labeled 'organic' must contain at least 95% organic ingredients.",
            "Organic",
            "🌱"
        ));
        
        tips.add(new DailyTip(
            "Preservatives",
            "BHA and BHT are preservatives that may have negative health effects in large amounts.",
            "Preservatives",
            "🧪"
        ));
        
        tips.add(new DailyTip(
            "Fiber Content",
            "A product with 3g or more fiber per serving is considered a good source of fiber.",
            "Nutrition",
            "🌾"
        ));
    }
    
    public static DailyTip getRandomTip() {
        int index = random.nextInt(tips.size());
        return tips.get(index);
    }
    
    public static List<DailyTip> getAllTips() {
        return new ArrayList<>(tips);
    }
} 