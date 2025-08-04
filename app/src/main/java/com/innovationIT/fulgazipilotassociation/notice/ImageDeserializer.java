package com.innovationIT.fulgazipilotassociation.notice;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ImageDeserializer implements JsonDeserializer<List<Image>> {
    @Override
    public List<Image> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        List<Image> images = new ArrayList<>();
        
        android.util.Log.d("ImageDeserializer", "Deserializing image field: " + json.toString());
        
        if (json.isJsonArray()) {
            // Handle array format: "image":[] or "image":[{"url":"...","file_name":"..."}, ...]
            android.util.Log.d("ImageDeserializer", "Image field is JSON array with " + json.getAsJsonArray().size() + " elements");
            if (json.getAsJsonArray().size() > 0) {
                // Array with objects
                for (JsonElement element : json.getAsJsonArray()) {
                    if (element.isJsonObject()) {
                        Image image = context.deserialize(element, Image.class);
                        if (image != null) {
                            images.add(image);
                            android.util.Log.d("ImageDeserializer", "Added image with URL: " + image.getUrl());
                        }
                    }
                }
            }
            // If empty array, return empty list
        } else if (json.isJsonObject()) {
            // Handle object format: "image":{"url":"...","file_name":"..."}
            android.util.Log.d("ImageDeserializer", "Image field is JSON object");
            Image image = context.deserialize(json, Image.class);
            if (image != null) {
                images.add(image);
                android.util.Log.d("ImageDeserializer", "Added image with URL: " + image.getUrl());
            }
        }
        
        android.util.Log.d("ImageDeserializer", "Returning " + images.size() + " images");
        return images;
    }
} 