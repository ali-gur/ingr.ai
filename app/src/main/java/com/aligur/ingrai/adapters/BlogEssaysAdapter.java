package com.aligur.ingrai.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.aligur.ingrai.R;
import com.aligur.ingrai.models.BlogEssay;
import java.util.List;

public class BlogEssaysAdapter extends RecyclerView.Adapter<BlogEssaysAdapter.EssayViewHolder> {
    private List<BlogEssay> essays;
    private OnEssayClickListener listener;

    public interface OnEssayClickListener {
        void onEssayClick(BlogEssay essay);
    }

    public BlogEssaysAdapter(List<BlogEssay> essays, OnEssayClickListener listener) {
        this.essays = essays;
        this.listener = listener;
    }

    @Override
    public EssayViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blog_essay, parent, false);
        return new EssayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(EssayViewHolder holder, int position) {
        BlogEssay essay = essays.get(position);
        holder.bind(essay);
    }

    @Override
    public int getItemCount() {
        return essays.size();
    }

    class EssayViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvAuthor;
        private TextView tvReadingTime;
        private TextView tvPublishDate;
        private View cardView;

        public EssayViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_essay_title);
            tvAuthor = itemView.findViewById(R.id.tv_essay_author);
            tvReadingTime = itemView.findViewById(R.id.tv_reading_time);
            tvPublishDate = itemView.findViewById(R.id.tv_publish_date);
            cardView = itemView.findViewById(R.id.card_essay);
        }

        public void bind(BlogEssay essay) {
            tvTitle.setText(essay.getTitle());
            tvAuthor.setText("By " + essay.getAuthor());
            tvReadingTime.setText(essay.getReadingTimeMinutes() + " min read");
            tvPublishDate.setText(essay.getPublishDate());
            
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEssayClick(essay);
                }
            });
        }
    }
} 