package edu.alaqsa.videosearch;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;

import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends
        RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    // Videos List
    private final ArrayList<Video> videoList = new ArrayList<>();


    // Constructor
    public VideoAdapter() {

    }


    // Update Videos List
    public void setVideos(List<Video> videos) {

        videoList.clear();

        if (videos != null) {

            videoList.addAll(videos);

        }

        notifyDataSetChanged();

    }


    // Create Video Card
    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_video,
                        parent,
                        false
                );

        return new VideoViewHolder(view);

    }


    // Bind Video Data
    @Override
    public void onBindViewHolder(
            @NonNull VideoViewHolder holder,
            int position) {

        Video currentVideo = videoList.get(position);

        holder.bindTo(currentVideo);

    }


    // Get Number of Videos
    @Override
    public int getItemCount() {

        return videoList.size();

    }


    // Video ViewHolder Class
    public static class VideoViewHolder
            extends RecyclerView.ViewHolder {

        // Video Thumbnail
        private final ImageView thumbnail;

        // Video Information
        private final TextView title;
        private final TextView channel;
        private final TextView time;
        private final TextView description;


        // ViewHolder Constructor
        public VideoViewHolder(@NonNull View itemView) {

            super(itemView);

            thumbnail = itemView.findViewById(R.id.thumbnail);

            title = itemView.findViewById(R.id.title);

            channel = itemView.findViewById(R.id.channel);

            time = itemView.findViewById(R.id.time);

            description = itemView.findViewById(R.id.description);

        }


        // Display Video Information
        public void bindTo(Video video) {

            // Display Video Title
            title.setText(
                    decodeText(video.getTitle())
            );


            // Display Channel Name
            channel.setText(
                    decodeText(video.getChannel())
            );


            // Display Description
            if (video.getDescription().trim().isEmpty()) {

                description.setText(R.string.no_description);

            } else {

                description.setText(
                        decodeText(video.getDescription())
                );

            }


            // Display Publish Date and Time
            if (video.getPublishedAt().isEmpty()) {

                time.setText(R.string.no_time);

            } else {

                time.setText(
                        formatDate(video.getPublishedAt())
                );

            }


            // Load Thumbnail Using Glide
            Glide.with(itemView)
                    .load(video.getThumbnail())
                    .placeholder(R.color.line)
                    .error(R.drawable.ic_discover)
                    .centerCrop()
                    .into(thumbnail);


            // Open Video When Card is Clicked
            itemView.setOnClickListener(v -> {

                openVideo(video.getId());

            });

        }


        // Decode HTML Characters
        private String decodeText(String text) {

            return Html.fromHtml(
                    text.replace("<", "&lt;"),
                    Html.FROM_HTML_MODE_LEGACY
            ).toString();

        }


        // Format Publish Date and Time
        private String formatDate(String publishedAt) {

            try {

                Instant instant = Instant.parse(publishedAt);

                DateTimeFormatter formatter =
                        DateTimeFormatter.ofLocalizedDateTime(
                                FormatStyle.MEDIUM,
                                FormatStyle.SHORT
                        ).withZone(ZoneId.systemDefault());

                return formatter.format(instant);

            } catch (DateTimeParseException e) {

                return publishedAt;

            }

        }


        // Open Video on YouTube
        private void openVideo(String videoId) {

            Uri videoUri = Uri.parse(
                            "https://www.youtube.com/watch"
                    ).buildUpon()
                    .appendQueryParameter("v", videoId)
                    .build();

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    videoUri
            );

            try {

                itemView.getContext().startActivity(intent);

            } catch (ActivityNotFoundException e) {

                Toast.makeText(
                        itemView.getContext(),
                        R.string.no_player,
                        Toast.LENGTH_SHORT
                ).show();

            }

        }

    }

}