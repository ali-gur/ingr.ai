package com.aligur.ingrai.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.BlogEssay;
import com.aligur.ingrai.models.BlogTopic;
import com.aligur.ingrai.utils.BlogContentManager;
import com.aligur.ingrai.adapters.BlogEssaysAdapter;
import java.util.List;

public class BlogEssaysActivity extends Activity {
    private RecyclerView recyclerView;
    private BlogEssaysAdapter adapter;
    private String topicId;
    private String topicTitle;
    private ImageButton btnBack;
    private TextView tvTopicTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_essays);

        topicId = getIntent().getStringExtra("topic_id");
        topicTitle = getIntent().getStringExtra("topic_title");

        // Initialize views
        btnBack = findViewById(R.id.btn_back);
        tvTopicTitle = findViewById(R.id.tv_topic_title);
        recyclerView = findViewById(R.id.recycler_essays);
        
        // Set up back button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        
        // Set topic title
        if (tvTopicTitle != null && topicTitle != null) {
            tvTopicTitle.setText("📖 " + topicTitle);
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        BlogTopic topic = BlogContentManager.getTopicById(topicId);
        if (topic != null) {
            List<BlogEssay> essays = topic.getEssays();
            adapter = new BlogEssaysAdapter(essays, essay -> {
                Intent intent = new Intent(this, BlogEssayDetailActivity.class);
                intent.putExtra("topic_id", topicId);
                intent.putExtra("essay_id", essay.getId());
                startActivity(intent);
            });
            
            recyclerView.setAdapter(adapter);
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