package com.aligur.ingrai.network;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import java.util.Iterator;

public class GeminiClient {
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";
    private static final String TAG = "GeminiClient";

    public static String sendRequest(String apiKey, String prompt, String base64Image) throws Exception {
        long startTime = System.currentTimeMillis();
        Log.d(TAG, "=== GEMINI API REQUEST START ===");
        Log.d(TAG, "Timestamp: " + startTime);
        Log.d(TAG, "API Key length: " + (apiKey != null ? apiKey.length() : 0));
        Log.d(TAG, "API Key starts with: " + (apiKey != null ? apiKey.substring(0, Math.min(10, apiKey.length())) + "..." : "null"));
        
        Log.d(TAG, "Prompt length: " + (prompt != null ? prompt.length() : 0));
        Log.d(TAG, "Full prompt:\n" + prompt);
        
        Log.d(TAG, "Base64 image length: " + (base64Image != null ? base64Image.length() : 0));
        if (base64Image != null) {
            Log.d(TAG, "Base64 image starts with: " + base64Image.substring(0, Math.min(50, base64Image.length())) + "...");
        }

        URL url = new URL(API_URL + apiKey);
        Log.d(TAG, "Request URL: " + url.toString());
        
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        conn.setConnectTimeout(30000); // 30 seconds
        conn.setReadTimeout(60000); // 60 seconds
        
        Log.d(TAG, "Connection timeout: " + conn.getConnectTimeout() + "ms");
        Log.d(TAG, "Read timeout: " + conn.getReadTimeout() + "ms");

        String payload = buildPayload(prompt, base64Image);
        Log.d(TAG, "Payload size: " + payload.length() + " characters");
        Log.d(TAG, "Full JSON payload:\n" + payload);

        long writeStartTime = System.currentTimeMillis();
        try (OutputStream os = conn.getOutputStream()) {
            byte[] payloadBytes = payload.getBytes("UTF-8");
            Log.d(TAG, "Writing " + payloadBytes.length + " bytes to connection...");
            os.write(payloadBytes);
            os.flush();
            long writeEndTime = System.currentTimeMillis();
            Log.d(TAG, "Payload sent successfully in " + (writeEndTime - writeStartTime) + "ms");
        } catch (Exception e) {
            Log.e(TAG, "Failed to write payload to connection", e);
            throw e;
        }

        long responseStartTime = System.currentTimeMillis();
        int responseCode = conn.getResponseCode();
        long responseEndTime = System.currentTimeMillis();
        Log.d(TAG, "Response received in " + (responseEndTime - responseStartTime) + "ms");
        Log.d(TAG, "HTTP Response Code: " + responseCode);
        Log.d(TAG, "Response Message: " + conn.getResponseMessage());

        // Log all response headers
        Log.d(TAG, "Response Headers:");
        for (String key : conn.getHeaderFields().keySet()) {
            if (key != null) {
                Log.d(TAG, "  " + key + ": " + conn.getHeaderField(key));
            }
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(
                responseCode >= 200 && responseCode < 300 ? conn.getInputStream() : conn.getErrorStream()
        ));

        StringBuilder responseBuilder = new StringBuilder();
        String line;
        int lineCount = 0;
        while ((line = in.readLine()) != null) {
            responseBuilder.append(line);
            lineCount++;
        }
        in.close();

        String raw = responseBuilder.toString();
        Log.d(TAG, "Raw response line count: " + lineCount);
        Log.d(TAG, "Raw response size: " + raw.length() + " characters");
        Log.d(TAG, "Raw Gemini response:\n" + raw);

        if (responseCode < 200 || responseCode >= 300) {
            Log.e(TAG, "HTTP Error Response Code: " + responseCode);
            Log.e(TAG, "Error Response Body:\n" + raw);
            throw new RuntimeException("HTTP Error " + responseCode + ": " + conn.getResponseMessage());
        }

        try {
            Log.d(TAG, "=== PARSING GEMINI RESPONSE ===");
            JSONObject root = new JSONObject(raw);
            Log.d(TAG, "Root JSON keys: " + getJsonKeys(root));
            
            if (!root.has("candidates")) {
                Log.e(TAG, "No 'candidates' field in response");
                Log.e(TAG, "Available fields: " + getJsonKeys(root));
                throw new RuntimeException("No 'candidates' field in Gemini response");
            }
            
            JSONArray candidates = root.getJSONArray("candidates");
            Log.d(TAG, "Candidates array length: " + candidates.length());
            
            if (candidates.length() == 0) {
                Log.e(TAG, "Candidates array is empty");
                throw new RuntimeException("No candidates in Gemini response");
            }
            
            JSONObject firstCandidate = candidates.getJSONObject(0);
            Log.d(TAG, "First candidate keys: " + getJsonKeys(firstCandidate));
            
            if (!firstCandidate.has("content")) {
                Log.e(TAG, "No 'content' field in first candidate");
                throw new RuntimeException("No 'content' field in Gemini response candidate");
            }
            
            JSONObject content = firstCandidate.getJSONObject("content");
            Log.d(TAG, "Content keys: " + getJsonKeys(content));
            
            if (!content.has("parts")) {
                Log.e(TAG, "No 'parts' field in content");
                throw new RuntimeException("No 'parts' field in Gemini response content");
            }
            
            JSONArray parts = content.getJSONArray("parts");
            Log.d(TAG, "Parts array length: " + parts.length());
            
            if (parts.length() == 0) {
                Log.e(TAG, "Parts array is empty");
                throw new RuntimeException("No parts in Gemini response content");
            }
            
            JSONObject firstPart = parts.getJSONObject(0);
            Log.d(TAG, "First part keys: " + getJsonKeys(firstPart));
            
            if (!firstPart.has("text")) {
                Log.e(TAG, "No 'text' field in first part");
                throw new RuntimeException("No 'text' field in Gemini response part");
            }

            String text = firstPart.getString("text");
            Log.d(TAG, "Extracted text length: " + text.length());
            Log.d(TAG, "Raw extracted text:\n" + text);

            // Strip code fences like ```json ... ```
            String originalText = text;
            if (text.startsWith("```json") || text.startsWith("```")) {
                text = text.replaceAll("^```json\\s*|```$", "").trim();
                Log.d(TAG, "Stripped code fences. Original length: " + originalText.length() + ", New length: " + text.length());
            }

            Log.d(TAG, "Cleaned JSON text:\n" + text);

            // Validate JSON structure
            try {
                JSONObject structured = new JSONObject(text);
                Log.d(TAG, "Successfully parsed JSON object");
                Log.d(TAG, "JSON object keys: " + getJsonKeys(structured));
                
                if (structured.has("ingredients")) {
                    JSONArray ingredients = structured.getJSONArray("ingredients");
                    Log.d(TAG, "Found ingredients array with " + ingredients.length() + " items");
                } else {
                    Log.w(TAG, "No 'ingredients' field in parsed JSON");
                }
                
                long totalTime = System.currentTimeMillis() - startTime;
                Log.d(TAG, "=== GEMINI API REQUEST COMPLETE ===");
                Log.d(TAG, "Total request time: " + totalTime + "ms");
                Log.d(TAG, "Final structured response:\n" + structured.toString());
                
                return structured.toString();
            } catch (JSONException e) {
                Log.e(TAG, "Failed to parse cleaned text as JSON", e);
                Log.e(TAG, "Cleaned text that failed to parse:\n" + text);
                throw new RuntimeException("Failed to parse cleaned text as JSON: " + e.getMessage(), e);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Failed to extract structured content from Gemini response", e);
            Log.e(TAG, "Raw response that caused error:\n" + raw);
            throw new RuntimeException("Failed to extract structured content from Gemini response: " + e.getMessage(), e);
        }
    }

    private static String buildPayload(String prompt, String base64Image) {
        try {
            Log.d(TAG, "=== BUILDING GEMINI PAYLOAD ===");
            
            JSONObject imageData = new JSONObject();
            imageData.put("mimeType", "image/jpeg");
            imageData.put("data", base64Image);
            Log.d(TAG, "Image data object created with mimeType: image/jpeg");

            JSONObject imagePart = new JSONObject();
            imagePart.put("inlineData", imageData);
            Log.d(TAG, "Image part created");

            JSONObject textPart = new JSONObject();
            textPart.put("text", prompt);
            Log.d(TAG, "Text part created with prompt length: " + prompt.length());

            JSONArray partsArray = new JSONArray();
            partsArray.put(textPart);
            partsArray.put(imagePart);
            Log.d(TAG, "Parts array created with " + partsArray.length() + " parts");

            JSONObject userContent = new JSONObject();
            userContent.put("role", "user");
            userContent.put("parts", partsArray);
            Log.d(TAG, "User content object created with role: user");

            JSONArray contents = new JSONArray();
            contents.put(userContent);
            Log.d(TAG, "Contents array created with " + contents.length() + " content items");

            JSONObject payload = new JSONObject();
            payload.put("contents", contents);
            Log.d(TAG, "Final payload object created");

            String payloadString = payload.toString();
            Log.d(TAG, "Payload built successfully. Size: " + payloadString.length() + " characters");
            Log.d(TAG, "Payload structure:\n" + payloadString);
            
            return payloadString;

        } catch (Exception e) {
            Log.e(TAG, "Failed to build JSON payload", e);
            throw new RuntimeException("Failed to build JSON payload: " + e.getMessage(), e);
        }
    }

    private static String getJsonKeys(JSONObject jsonObject) {
        StringBuilder keys = new StringBuilder();
        boolean first = true;
        Iterator<String> iterator = jsonObject.keys();
        while (iterator.hasNext()) {
            String key = iterator.next();
            if (!first) {
                keys.append(", ");
            }
            keys.append(key);
            first = false;
        }
        return keys.toString();
    }
}
