package com.aligur.ingrai.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.BlogTopic;
import com.aligur.ingrai.utils.BlogContentManager;
import com.aligur.ingrai.adapters.BlogTopicsAdapter;
import java.util.List;

public class BlogTopicsActivity extends Activity {
    private RecyclerView recyclerView;
    private BlogTopicsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_topics);

        // Setup back button
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_topics);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        
        List<BlogTopic> topics = BlogContentManager.getAllTopics();
        adapter = new BlogTopicsAdapter(topics, topic -> {
            Intent intent = new Intent(this, BlogEssaysActivity.class);
            intent.putExtra("topic_id", topic.getId());
            intent.putExtra("topic_title", topic.getTitle());
            startActivity(intent);
        });
        
        recyclerView.setAdapter(adapter);
    }
} 