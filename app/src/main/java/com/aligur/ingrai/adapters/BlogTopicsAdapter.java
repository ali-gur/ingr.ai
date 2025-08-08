package com.aligur.ingrai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.BlogTopic;
import java.util.List;

public class BlogTopicsAdapter extends RecyclerView.Adapter<BlogTopicsAdapter.TopicViewHolder> {
    private List<BlogTopic> topics;
    private OnTopicClickListener listener;

    public interface OnTopicClickListener {
        void onTopicClick(BlogTopic topic);
    }

    public BlogTopicsAdapter(List<BlogTopic> topics, OnTopicClickListener listener) {
        this.topics = topics;
        this.listener = listener;
    }

    @Override
    public TopicViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blog_topic, parent, false);
        return new TopicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(TopicViewHolder holder, int position) {
        BlogTopic topic = topics.get(position);
        holder.bind(topic);
    }

    @Override
    public int getItemCount() {
        return topics.size();
    }

    class TopicViewHolder extends RecyclerView.ViewHolder {
        private TextView tvIcon;
        private TextView tvTitle;
        private TextView tvDescription;
        private View cardView;

        public TopicViewHolder(View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tv_topic_icon);
            tvTitle = itemView.findViewById(R.id.tv_topic_title);
            tvDescription = itemView.findViewById(R.id.tv_topic_description);
            cardView = itemView.findViewById(R.id.card_topic);
        }

        public void bind(BlogTopic topic) {
            tvIcon.setText(topic.getIcon());
            tvTitle.setText(topic.getTitle());
            tvDescription.setText(topic.getDescription());
            
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTopicClick(topic);
                }
            });
        }
    }
} 