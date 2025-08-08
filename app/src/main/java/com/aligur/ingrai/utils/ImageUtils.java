package com.aligur.ingrai.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtils {
    public static String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Increased quality from 90 to 100 for better image clarity
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
        byte[] imageBytes = baos.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
    }
    
    /**
     * Create a temporary file for camera image capture
     */
    public static File createTempImageFile(Context context) throws IOException {
        String imageFileName = "CAMERA_" + System.currentTimeMillis();
        File storageDir = context.getFilesDir();
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }
    
    /**
     * Load a bitmap from file with optimized quality and correct orientation
     */
    public static Bitmap loadBitmapFromFile(String filePath) {
        return loadBitmapFromFile(filePath, true);
    }
    
    /**
     * Load a bitmap from file with optional orientation correction
     */
    public static Bitmap loadBitmapFromFile(String filePath, boolean correctOrientation) {
        // Load image with high quality settings
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inSampleSize = 1; // Full resolution
        
        Bitmap bitmap = BitmapFactory.decodeFile(filePath, options);
        
        if (bitmap != null && correctOrientation) {
            // Fix orientation based on EXIF data
            bitmap = fixImageOrientation(bitmap, filePath);
        }
        
        return bitmap;
    }
    
    /**
     * Fix image orientation based on EXIF data
     */
    public static Bitmap fixImageOrientation(Bitmap bitmap, String filePath) {
        try {
            ExifInterface exif = new ExifInterface(filePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            
            android.util.Log.d("ImageUtils", "EXIF orientation: " + orientation + " for file: " + filePath);
            
            Matrix matrix = new Matrix();
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90); // 90 degrees clockwise
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(-90); // 270 degrees = -90 degrees
                    break;
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                    matrix.setScale(-1, 1);
                    break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                    matrix.setScale(1, -1);
                    break;
                case ExifInterface.ORIENTATION_TRANSPOSE:
                    matrix.postRotate(90);
                    matrix.postScale(-1, 1);
                    break;
                case ExifInterface.ORIENTATION_TRANSVERSE:
                    matrix.postRotate(-90);
                    matrix.postScale(-1, 1);
                    break;
                default:
                    return bitmap; // No rotation needed
            }
            
            // Create rotated bitmap
            Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            
            // Recycle original bitmap if different
            if (rotatedBitmap != bitmap) {
                bitmap.recycle();
            }
            
            return rotatedBitmap;
            
        } catch (IOException e) {
            e.printStackTrace();
            // Return original bitmap if EXIF reading fails
            return bitmap;
        }
    }
    
    /**
     * Load a bitmap from URI with optimized quality
     */
    public static Bitmap loadBitmapFromUri(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inSampleSize = 1; // Full resolution
        
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream, null, options);
        if (inputStream != null) {
            inputStream.close();
        }
        return bitmap;
    }
    
    /**
     * Save a bitmap to internal storage and return the file path
     */
    public static String saveBitmapToInternalStorage(Context context, Bitmap bitmap) throws IOException {
        String fileName = "scan_image_" + System.currentTimeMillis() + ".jpg";
        File file = new File(context.getFilesDir(), fileName);
        
        FileOutputStream fos = new FileOutputStream(file);
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        fos.flush();
        fos.close();
        
        return file.getAbsolutePath();
    }
    
    /**
     * Save a bitmap with proper orientation correction
     */
    public static String saveBitmapWithOrientationFix(Context context, Bitmap bitmap, String originalFilePath) throws IOException {
        // First apply orientation correction
        Bitmap correctedBitmap = fixImageOrientation(bitmap, originalFilePath);
        
        // Save the corrected bitmap
        String fileName = "scan_image_" + System.currentTimeMillis() + ".jpg";
        File file = new File(context.getFilesDir(), fileName);
        
        FileOutputStream fos = new FileOutputStream(file);
        correctedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        fos.flush();
        fos.close();
        
        // Recycle corrected bitmap if it's different from original
        if (correctedBitmap != bitmap) {
            correctedBitmap.recycle();
        }
        
        return file.getAbsolutePath();
    }
    
    /**
     * Delete a file from the given path
     */
    public static boolean deleteImageFile(String filePath) {
        if (filePath != null) {
            File file = new File(filePath);
            return file.exists() && file.delete();
        }
        return false;
    }
} 