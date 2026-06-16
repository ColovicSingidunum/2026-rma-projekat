package com.selfstorage.rma.ui.catalog;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.selfstorage.rma.R;
import com.selfstorage.rma.data.remote.dto.UnitResponse;
import com.selfstorage.rma.data.remote.dto.UnitTypeResponse;
import com.selfstorage.rma.databinding.FragmentUnitListBinding;
import com.selfstorage.rma.ui.Refreshable;
import com.selfstorage.rma.util.Resource;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment koji prikazuje katalog slobodnih jedinica sa filterom po tipu i osvežavanjem povlačenjem.
 */
public class UnitListFragment extends Fragment implements Refreshable {

    private FragmentUnitListBinding binding;
    private CatalogViewModel viewModel;
    private UnitAdapter adapter;

    private final List<UnitResponse> allUnits = new ArrayList<>();
    private final List<Long> typeIds = new ArrayList<>();
    private long selectedTypeId = -1;
    private boolean hasError = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentUnitListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(CatalogViewModel.class);

        adapter = new UnitAdapter(unit ->
                startActivity(UnitDetailActivity.newIntent(requireContext(), unit)));
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.load());
        binding.btnRetry.setOnClickListener(v -> {
            binding.errorState.setVisibility(View.GONE);
            binding.progress.setVisibility(View.VISIBLE);
            viewModel.load();
        });

        binding.inputType.setText(getString(R.string.filter_all_types), false);
        binding.inputType.setOnItemClickListener((parent, view1, position, id) -> {
            selectedTypeId = typeIds.get(position);
            applyFilter();
        });

        viewModel.getTypes().observe(getViewLifecycleOwner(), this::renderTypes);
        viewModel.getUnits().observe(getViewLifecycleOwner(), this::renderUnits);
    }

    private void renderTypes(Resource<List<UnitTypeResponse>> res) {
        if (!res.isSuccess() || res.data == null) {
            return;
        }
        List<String> labels = new ArrayList<>();
        typeIds.clear();
        labels.add(getString(R.string.filter_all_types));
        typeIds.add(-1L);
        for (UnitTypeResponse t : res.data) {
            labels.add(t.naziv);
            typeIds.add(t.id);
        }
        binding.inputType.setSimpleItems(labels.toArray(new String[0]));
        int selectedIndex = typeIds.indexOf(selectedTypeId);
        if (selectedIndex < 0) {
            selectedIndex = 0;
            selectedTypeId = -1;
        }
        binding.inputType.setText(labels.get(selectedIndex), false);
        applyFilter();
    }

    private void renderUnits(Resource<List<UnitResponse>> res) {
        boolean loading = res.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (!loading) {
            binding.swipeRefresh.setRefreshing(false);
        }
        binding.bannerOffline.setVisibility(res.fromCache ? View.VISIBLE : View.GONE);

        if (res.isSuccess() && res.data != null) {
            hasError = false;
            binding.errorState.setVisibility(View.GONE);
            allUnits.clear();
            allUnits.addAll(res.data);
            applyFilter();
        } else if (res.status == Resource.Status.ERROR) {
            hasError = true;
            allUnits.clear();
            adapter.submit(allUnits);
            binding.empty.setVisibility(View.GONE);
            binding.errorState.setVisibility(View.VISIBLE);
        }
    }

    /** Filtrira učitane jedinice po izabranom tipu i ažurira prazno stanje. */
    private void applyFilter() {
        List<UnitResponse> filtered = new ArrayList<>();
        for (UnitResponse u : allUnits) {
            if (selectedTypeId == -1 || (u.unitTypeId != null && u.unitTypeId == selectedTypeId)) {
                filtered.add(u);
            }
        }
        adapter.submit(filtered);
        boolean empty = !hasError && filtered.isEmpty()
                && binding.progress.getVisibility() == View.GONE;
        binding.empty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void refresh() {
        if (viewModel != null) {
            viewModel.load();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
