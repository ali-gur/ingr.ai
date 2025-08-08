package com.aligur.ingrai.utils;

import com.aligur.ingrai.models.BlogTopic;
import com.aligur.ingrai.models.BlogEssay;
import java.util.ArrayList;
import java.util.List;

public class BlogContentManager {
    private static final List<BlogTopic> topics = new ArrayList<>();
    
    static {
        initializeTopics();
    }
    
    private static void initializeTopics() {
        // Additives Topic
        List<BlogEssay> additivesEssays = new ArrayList<>();
        additivesEssays.add(new BlogEssay(
            "additives_001",
            "Understanding Food Additives: A Complete Guide",
            "Food additives are substances added to food to preserve flavor or enhance taste, appearance, or other sensory properties. " +
            "Some additives have been used for centuries, such as preserving food with salt, vinegar, or sugar. " +
            "Modern food additives are regulated by government agencies and must be proven safe before being approved for use.\n\n" +
            "Common types of additives include:\n" +
            "• Preservatives: Prevent spoilage\n" +
            "• Antioxidants: Prevent oxidation\n" +
            "• Flavor enhancers: Improve taste\n" +
            "• Colorants: Add or restore color\n" +
            "• Sweeteners: Provide sweetness\n\n" +
            "While most additives are safe, some people may be sensitive to certain ones. It's important to read labels and understand what you're consuming.",
            "Dr. Sarah Johnson",
            8,
            "2024-01-15",
            "additives, food safety, nutrition"
        ));
        
        additivesEssays.add(new BlogEssay(
            "additives_002",
            "MSG: Myths and Facts",
            "Monosodium glutamate (MSG) is one of the most controversial food additives. " +
            "It's a flavor enhancer that occurs naturally in some foods like tomatoes and cheese.\n\n" +
            "Common myths about MSG:\n" +
            "• Myth: MSG causes brain damage\n" +
            "• Fact: MSG is safe for most people\n" +
            "• Myth: MSG is only in Chinese food\n" +
            "• Fact: MSG is in many processed foods\n\n" +
            "Some people may experience 'Chinese Restaurant Syndrome' with symptoms like headache, sweating, and chest pain. " +
            "However, scientific studies have not consistently shown MSG to be the cause. " +
            "If you're sensitive to MSG, look for it on ingredient labels as 'monosodium glutamate' or 'E621'.",
            "Dr. Michael Chen",
            6,
            "2024-01-20",
            "MSG, E621, flavor enhancers, sensitivity"
        ));
        
        additivesEssays.add(new BlogEssay(
            "additives_003",
            "Artificial Colors: What You Need to Know",
            "Artificial food colors are synthetic dyes used to make food more visually appealing. " +
            "They're commonly found in candies, beverages, processed foods, and even some medications.\n\n" +
            "Common artificial colors:\n" +
            "• Red 40 (Allura Red)\n" +
            "• Yellow 5 (Tartrazine)\n" +
            "• Yellow 6 (Sunset Yellow)\n" +
            "• Blue 1 (Brilliant Blue)\n\n" +
            "Research suggests that some artificial colors may be linked to hyperactivity in children, " +
            "though the evidence is not conclusive. The European Union requires warning labels on foods containing certain artificial colors.\n\n" +
            "Natural alternatives include beet juice, turmeric, and spirulina for coloring foods naturally.",
            "Dr. Emily Rodriguez",
            7,
            "2024-01-25",
            "artificial colors, hyperactivity, natural alternatives"
        ));
        
        topics.add(new BlogTopic(
            "additives",
            "Food Additives",
            "Learn about common food additives, their purposes, and potential health effects",
            "🧪",
            "#FF6B6B",
            additivesEssays
        ));
        
        // Nutrition Topic
        List<BlogEssay> nutritionEssays = new ArrayList<>();
        nutritionEssays.add(new BlogEssay(
            "nutrition_001",
            "Reading Nutrition Labels: A Beginner's Guide",
            "Understanding nutrition labels is crucial for making informed food choices. " +
            "The information on these labels can help you compare products and choose healthier options.\n\n" +
            "Key elements to look for:\n" +
            "• Serving size: All information is based on this amount\n" +
            "• Calories: Energy content per serving\n" +
            "• Macronutrients: Protein, carbohydrates, and fats\n" +
            "• Micronutrients: Vitamins and minerals\n" +
            "• Ingredients list: Listed by weight (most to least)\n\n" +
            "Remember that 'low-fat' doesn't always mean healthy, and 'natural' doesn't always mean better. " +
            "Always check the ingredients list for a complete picture of what you're eating.",
            "Dr. Lisa Thompson",
            10,
            "2024-02-01",
            "nutrition labels, healthy eating, food choices"
        ));
        
        nutritionEssays.add(new BlogEssay(
            "nutrition_002",
            "Hidden Sugars in Processed Foods",
            "Sugar is added to many processed foods, often in forms you might not recognize. " +
            "Learning to identify these hidden sugars can help you make better dietary choices.\n\n" +
            "Common names for sugar:\n" +
            "• High fructose corn syrup\n" +
            "• Cane sugar\n" +
            "• Agave nectar\n" +
            "• Maltose\n" +
            "• Dextrose\n" +
            "• Sucrose\n\n" +
            "Foods that often contain hidden sugars:\n" +
            "• Bread and pasta sauces\n" +
            "• Yogurt and dairy products\n" +
            "• Granola and breakfast cereals\n" +
            "• Salad dressings\n" +
            "• Processed meats\n\n" +
            "The American Heart Association recommends limiting added sugars to 6 teaspoons (25g) per day for women and 9 teaspoons (36g) for men.",
            "Dr. James Wilson",
            9,
            "2024-02-05",
            "hidden sugars, processed foods, healthy eating"
        ));
        
        topics.add(new BlogTopic(
            "nutrition",
            "Nutrition Basics",
            "Essential knowledge about nutrition, reading labels, and making healthy food choices",
            "🥗",
            "#4ECDC4",
            nutritionEssays
        ));
        
        // Allergies Topic
        List<BlogEssay> allergiesEssays = new ArrayList<>();
        allergiesEssays.add(new BlogEssay(
            "allergies_001",
            "Common Food Allergies: Identification and Management",
            "Food allergies affect millions of people worldwide and can range from mild to life-threatening. " +
            "Understanding common allergens and how to identify them is crucial for safety.\n\n" +
            "The 'Big 8' allergens (responsible for 90% of food allergies):\n" +
            "• Milk\n" +
            "• Eggs\n" +
            "• Fish\n" +
            "• Shellfish\n" +
            "• Tree nuts\n" +
            "• Peanuts\n" +
            "• Wheat\n" +
            "• Soybeans\n\n" +
            "Symptoms of food allergies:\n" +
            "• Hives or skin rash\n" +
            "• Swelling of lips, tongue, or throat\n" +
            "• Difficulty breathing\n" +
            "• Nausea or vomiting\n" +
            "• Dizziness or fainting\n\n" +
            "Always read ingredient labels carefully and carry emergency medication if prescribed by your doctor.",
            "Dr. Amanda Foster",
            8,
            "2024-02-10",
            "food allergies, allergens, safety"
        ));
        
        allergiesEssays.add(new BlogEssay(
            "allergies_002",
            "Gluten Sensitivity vs Celiac Disease",
            "Gluten sensitivity and celiac disease are often confused, but they are different conditions " +
            "that require different approaches to management.\n\n" +
            "Celiac Disease:\n" +
            "• Autoimmune disorder\n" +
            "• Damages small intestine\n" +
            "• Requires strict gluten-free diet\n" +
            "• Can be diagnosed with blood tests and biopsy\n\n" +
            "Non-Celiac Gluten Sensitivity:\n" +
            "• Not autoimmune\n" +
            "• No intestinal damage\n" +
            "• Symptoms improve with gluten-free diet\n" +
            "• No specific diagnostic test\n\n" +
            "Common symptoms of both:\n" +
            "• Digestive issues (bloating, diarrhea)\n" +
            "• Fatigue\n" +
            "• Headaches\n" +
            "• Joint pain\n\n" +
            "If you suspect either condition, consult with a healthcare provider for proper diagnosis.",
            "Dr. Robert Kim",
            7,
            "2024-02-15",
            "gluten, celiac disease, sensitivity"
        ));
        
        topics.add(new BlogTopic(
            "allergies",
            "Food Allergies & Sensitivities",
            "Understanding food allergies, intolerances, and how to manage them safely",
            "⚠️",
            "#FFA726",
            allergiesEssays
        ));
        
        // Organic & Natural Topic
        List<BlogEssay> organicEssays = new ArrayList<>();
        organicEssays.add(new BlogEssay(
            "organic_001",
            "Organic vs Conventional: Making Informed Choices",
            "The choice between organic and conventional foods is complex and depends on various factors " +
            "including health concerns, environmental impact, and budget considerations.\n\n" +
            "Organic farming practices:\n" +
            "• No synthetic pesticides or fertilizers\n" +
            "• No genetically modified organisms (GMOs)\n" +
            "• No antibiotics or growth hormones in livestock\n" +
            "• Emphasis on soil health and biodiversity\n\n" +
            "Benefits of organic foods:\n" +
            "• Lower pesticide residues\n" +
            "• Higher levels of some nutrients\n" +
            "• Better for the environment\n" +
            "• No GMOs\n\n" +
            "Consider the 'Dirty Dozen' and 'Clean Fifteen' lists from the Environmental Working Group " +
            "to prioritize which foods to buy organic based on pesticide levels.",
            "Dr. Maria Garcia",
            9,
            "2024-02-20",
            "organic, conventional, pesticides, environment"
        ));
        
        organicEssays.add(new BlogEssay(
            "organic_002",
            "Understanding Food Labels: Natural, Organic, and More",
            "Food labels can be confusing with terms like 'natural,' 'organic,' 'non-GMO,' and 'free-range.' " +
            "Understanding what these labels mean can help you make better purchasing decisions.\n\n" +
            "Label definitions:\n" +
            "• Organic: Must meet USDA standards (95% organic ingredients)\n" +
            "• Natural: No official definition, often misleading\n" +
            "• Non-GMO: Contains no genetically modified organisms\n" +
            "• Free-range: Animals have access to outdoors\n" +
            "• Cage-free: Animals not kept in cages\n\n" +
            "The 'natural' label is not regulated and can be used on foods containing artificial ingredients. " +
            "Always read the ingredient list for the complete picture.",
            "Dr. David Park",
            6,
            "2024-02-25",
            "food labels, organic, natural, GMO"
        ));
        
        topics.add(new BlogTopic(
            "organic",
            "Organic & Natural Foods",
            "Understanding organic farming, natural foods, and making sustainable choices",
            "🌱",
            "#66BB6A",
            organicEssays
        ));
    }
    
    public static List<BlogTopic> getAllTopics() {
        return new ArrayList<>(topics);
    }
    
    public static BlogTopic getTopicById(String id) {
        for (BlogTopic topic : topics) {
            if (topic.getId().equals(id)) {
                return topic;
            }
        }
        return null;
    }
    
    public static BlogEssay getEssayById(String topicId, String essayId) {
        BlogTopic topic = getTopicById(topicId);
        if (topic != null) {
            for (BlogEssay essay : topic.getEssays()) {
                if (essay.getId().equals(essayId)) {
                    return essay;
                }
            }
        }
        return null;
    }
} 