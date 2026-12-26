package com.culturalflashcards.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemAchievementBinding;
import com.culturalflashcards.app.models.Achievement;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays locked and unlocked cultural achievement badges in a grid.
 */
public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder> {

    private final List<Achievement> items = new ArrayList<>();

    public void submitList(List<Achievement> achievements) {
        items.clear();
        if (achievements != null) {
            items.addAll(achievements);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AchievementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAchievementBinding binding = ItemAchievementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AchievementViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AchievementViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class AchievementViewHolder extends RecyclerView.ViewHolder {

        private final ItemAchievementBinding binding;

        AchievementViewHolder(ItemAchievementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Achievement achievement) {
            Context context = binding.getRoot().getContext();
            binding.tvAchievementTitle.setText(achievement.getTitle());
            binding.tvAchievementDesc.setText(achievement.getDescription());
            binding.tvAchievementStatus.setText(achievement.getProgressLabel());

            if (achievement.isUnlocked()) {
                binding.cardAchievement.setAlpha(1.0f);
                binding.cardAchievement.setStrokeColor(
                        ContextCompat.getColor(context, R.color.md_theme_primary));
                binding.ivAchievementIcon.setImageResource(R.drawable.ic_trophy);
                binding.ivAchievementIcon.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.md_theme_onPrimary)));
                ViewCompat.setBackgroundTintList(binding.containerAchievementIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.md_theme_primary)));
                binding.tvAchievementStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_on_success_container));
                ViewCompat.setBackgroundTintList(binding.tvAchievementStatus,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_success_container)));
            } else {
                binding.cardAchievement.setAlpha(0.72f);
                binding.cardAchievement.setStrokeColor(
                        ContextCompat.getColor(context, R.color.md_theme_outlineVariant));
                binding.ivAchievementIcon.setImageResource(R.drawable.ic_lock);
                binding.ivAchievementIcon.setImageTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.md_theme_onSurfaceVariant)));
                ViewCompat.setBackgroundTintList(binding.containerAchievementIcon,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.md_theme_surfaceContainerHigh)));
                binding.tvAchievementStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.md_theme_onSurfaceVariant));
                ViewCompat.setBackgroundTintList(binding.tvAchievementStatus,
                        ColorStateList.valueOf(ContextCompat.getColor(context, R.color.md_theme_surfaceContainer)));
            }
        }
    }
}
