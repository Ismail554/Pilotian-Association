package com.innovationIT.fulgazipilotassociation.utils;

import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;

public class TextExpansionHelper {
    
    private static final int WORD_LIMIT = 22;
    
    public static void setupExpandableText(TextView descriptionView, TextView readMoreBtn, String fullText) {
        if (fullText == null || fullText.trim().isEmpty()) {
            descriptionView.setText("");
            readMoreBtn.setVisibility(View.GONE);
            return;
        }
        
        String[] words = fullText.trim().split("\\s+");
        
        if (words.length <= WORD_LIMIT) {
            // Text is short enough, show full text
            descriptionView.setText(fullText);
            readMoreBtn.setVisibility(View.GONE);
        } else {
            // Text is too long, show truncated version with "Read More"
            String truncatedText = getTruncatedText(words);
            descriptionView.setText(truncatedText);
            readMoreBtn.setVisibility(View.VISIBLE);
            
            // Store full text in tag for later use
            descriptionView.setTag(fullText);
            
            // Set up click listener for "Read More"
            readMoreBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    descriptionView.setText(fullText);
                    readMoreBtn.setVisibility(View.GONE);
                }
            });
        }
    }
    
    private static String getTruncatedText(String[] words) {
        StringBuilder truncated = new StringBuilder();
        for (int i = 0; i < WORD_LIMIT; i++) {
            if (i > 0) truncated.append(" ");
            truncated.append(words[i]);
        }
        return truncated.toString() + "...";
    }
    
    public static boolean isTextLong(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String[] words = text.trim().split("\\s+");
        return words.length > WORD_LIMIT;
    }
} 