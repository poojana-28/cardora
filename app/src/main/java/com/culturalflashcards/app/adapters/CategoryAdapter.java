package com.culturalflashcards.app.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ItemCategoryBinding;
import com.culturalflashcards.app.models.CultureCategory;
import com.culturalflashcards.app.utilities.CategoryIconMapper;
import com.culturalflashcards.app.utilities.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter for displaying cultural category cards with illustrations.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(CultureCategory category);
    }

    private final List<CultureCategory> items = new ArrayList<>();
    private final OnCategoryClickListener listener;

    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CultureCategory> categories) {
        items.clear();
        if (categories != null) {
            items.addAll(categories);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CultureCategory category, OnCategoryClickListener listener) {
            binding.tvCategoryName.setText(category.getName());
            binding.tvCategoryRegion.setText(category.getRegion());
            binding.tvCategoryDescription.setText(category.getDescription());
            binding.tvCategoryCount.setText(UiUtils.formatRatio(
                    category.getMasteredCount(), category.getCardCount()) + " mastered");
            binding.progressCategory.setProgress(category.getProgressPercent());

            binding.ivCategoryIcon.setImageResource(
                    CategoryIconMapper.resolveIcon(category.getIconKey()));

            int fallback = ContextCompat.getColor(binding.getRoot().getContext(), R.color.md_theme_primary);
            int accent = UiUtils.parseColorSafe(category.getAccentColorHex(), fallback);
            ViewCompat.setBackgroundTintList(
                    binding.containerCategoryIcon, ColorStateList.valueOf(accent));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryClick(category);
                }
            });
        }
    }
}
