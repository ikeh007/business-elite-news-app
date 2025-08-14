package com.businesselitesafrica;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.Spanned;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.text.HtmlCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import java.util.List;

public class PostsAdapter extends RecyclerView.Adapter<PostsAdapter.ViewHolder> {
    private final List<Post> posts;
    private final Context context;



    public PostsAdapter(Context context, List<Post> posts) {
        this.context = context;
        this.posts = posts;


    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(view);


    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Post post = posts.get(position);

        if (post == null) return;

        // Safely retrieve and format post data
        String title = post.getTitle() != null ? post.getTitle() : "No Title";
        String content = post.getContent() != null ? post.getContent() : "No Content";
        String date = post.getDate() != null ? post.getDate() : "No Date";

        holder.postTitle.setText(title);

        // Sanitize and format HTML content
        if (!content.isEmpty()) {
            content = content.replaceAll("(?i)<br */?>", "\n");
        }
        Spanned formattedContent = HtmlCompat.fromHtml(content, HtmlCompat.FROM_HTML_MODE_COMPACT);
        holder.postContent.setText(formattedContent);

        holder.postDate.setText(date);

        // Load image using Glide
        String imageUrl = post.getImageUrl();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.placeholder_img)
                    .error(android.R.drawable.ic_dialog_alert)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(holder.postImage);
            holder.postImage.setVisibility(View.VISIBLE);
        } else {
            holder.postImage.setVisibility(View.GONE);
        }

        AdRequest adRequest = new AdRequest.Builder().build();
        holder.adView.loadAd(adRequest);

        // Click listener with double-click prevention
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private static long lastClickTime = 0;

            @Override
            public void onClick(View v) {
                if (System.currentTimeMillis() - lastClickTime < 1000) return;
                lastClickTime = System.currentTimeMillis();

                if (post.getLink() != null && !post.getLink().isEmpty()) {
                    Intent intent = new Intent(context, PostDetailsActivity.class);
                    intent.putExtra("url", post.getLink());
                    context.startActivity(intent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return (posts != null) ? posts.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView postTitle, postContent, postDate;
        ImageView postImage;
        AdView adView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            postTitle = itemView.findViewById(R.id.postTitle);
            postContent = itemView.findViewById(R.id.postContent);
            postDate = itemView.findViewById(R.id.postDate);
            postImage = itemView.findViewById(R.id.postImage);
            adView = itemView.findViewById(R.id.banner_ad_view);


        }



    }
}
