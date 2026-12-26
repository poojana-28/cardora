package com.culturalflashcards.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

import com.culturalflashcards.app.database.CulturalRepository;
import com.culturalflashcards.app.utilities.PreferenceManager;

/**
 * Reusable base fragment providing safe ViewBinding lifecycle management
 * and shared access to the repository and preference manager.
 */
public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {

    private VB binding;
    private CulturalRepository repository;
    private PreferenceManager preferenceManager;

    @NonNull
    protected abstract VB inflateBinding(@NonNull LayoutInflater inflater,
                                         @Nullable ViewGroup container);

    protected abstract void setupViews(@NonNull View view, @Nullable Bundle savedInstanceState);

    /**
     * Called when this fragment becomes visible via NavigationManager hide/show switching.
     */
    public void onTabSelected() {
        // Optional hook for subclasses to refresh stats
    }

    /**
     * Called when the user taps the already-active bottom navigation item.
     */
    public void onTabReselected() {
        // Optional hook for subclasses (e.g., scroll to top)
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = inflateBinding(inflater, container);
        repository = CulturalRepository.getInstance(requireContext());
        preferenceManager = new PreferenceManager(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupViews(view, savedInstanceState);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && binding != null) {
            onTabSelected();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    protected VB getBinding() {
        return binding;
    }

    protected boolean isBindingAvailable() {
        return binding != null && isAdded();
    }

    protected CulturalRepository getRepository() {
        if (repository == null) {
            repository = CulturalRepository.getInstance(requireContext());
        }
        return repository;
    }

    protected PreferenceManager getPreferenceManager() {
        if (preferenceManager == null) {
            preferenceManager = new PreferenceManager(requireContext());
        }
        return preferenceManager;
    }
}
