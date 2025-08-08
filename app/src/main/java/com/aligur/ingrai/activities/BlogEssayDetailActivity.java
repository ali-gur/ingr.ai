package com.aligur.ingrai.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.BlogEssay;
import com.aligur.ingrai.utils.BlogContentManager;

public class BlogEssayDetailActivity extends Activity {
    private TextView tvTitle;
    private TextView tvAuthor;
    private TextView tvReadingTime;
    private TextView tvPublishDate;
    private TextView tvContent;
    private TextView tvTags;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_essay_detail);

        // Enable back button
        if (getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initializeViews();
        loadEssay();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        tvTitle = findViewById(R.id.tv_essay_title);
        tvAuthor = findViewById(R.id.tv_essay_author);
        tvReadingTime = findViewById(R.id.tv_reading_time);
        tvPublishDate = findViewById(R.id.tv_publish_date);
        tvContent = findViewById(R.id.tv_essay_content);
        tvTags = findViewById(R.id.tv_essay_tags);
        
        // Set up back button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadEssay() {
        String topicId = getIntent().getStringExtra("topic_id");
        String essayId = getIntent().getStringExtra("essay_id");
        
        BlogEssay essay = BlogContentManager.getEssayById(topicId, essayId);
        if (essay != null) {
            tvTitle.setText(essay.getTitle());
            tvAuthor.setText("By " + essay.getAuthor());
            tvReadingTime.setText(essay.getReadingTimeMinutes() + " min read");
            tvPublishDate.setText(essay.getPublishDate());
            tvContent.setText(essay.getContent());
            tvTags.setText("Tags: " + essay.getTags());
            
            if (getActionBar() != null) {
                getActionBar().setTitle(essay.getTitle());
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 