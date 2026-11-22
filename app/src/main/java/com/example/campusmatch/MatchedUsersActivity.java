package com.example.campusmatch;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusmatch.data.MatchAnalyticsProvider;
import com.example.campusmatch.data.MatchedUser;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MatchedUsersActivity extends AppCompatActivity {

    private EditText etSearchMatched;
    private Chip chipAll, chipMale, chipFemale;
    private MaterialButton btnSort;
    private TextView tvMatchedUsersCountSummary;

    private MatchedUserAdapter adapter;
    private List<MatchedUser> fullList;

    private String searchQuery = "";
    private String selectedGender = "ALL"; // "ALL", "Nam", "Nữ"
    private boolean sortByAge = false; // false = Mới nhất, true = Tuổi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matched_users);

        ImageView btnBack = findViewById(R.id.btnBackMatchedUsers);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        etSearchMatched = findViewById(R.id.etSearchMatched);
        chipAll = findViewById(R.id.chipAll);
        chipMale = findViewById(R.id.chipMale);
        chipFemale = findViewById(R.id.chipFemale);
        btnSort = findViewById(R.id.btnSort);
        tvMatchedUsersCountSummary = findViewById(R.id.tvMatchedUsersCountSummary);
        RecyclerView rvMatchedUsers = findViewById(R.id.rvMatchedUsers);

        fullList = MatchAnalyticsProvider.getMatchedUsers();

        adapter = new MatchedUserAdapter();
        rvMatchedUsers.setLayoutManager(new LinearLayoutManager(this));
        rvMatchedUsers.setAdapter(adapter);

        setupListeners();
        applyFilterAndSort();
    }

    private void setupListeners() {
        etSearchMatched.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilterAndSort();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        if (chipAll != null) chipAll.setOnClickListener(v -> { selectedGender = "ALL"; applyFilterAndSort(); });
        if (chipMale != null) chipMale.setOnClickListener(v -> { selectedGender = "Nam"; applyFilterAndSort(); });
        if (chipFemale != null) chipFemale.setOnClickListener(v -> { selectedGender = "Nữ"; applyFilterAndSort(); });

        if (btnSort != null) {
            btnSort.setOnClickListener(v -> {
                sortByAge = !sortByAge;
                btnSort.setText(sortByAge ? "🎂 Theo tuổi" : "🔃 Mới nhất");
                applyFilterAndSort();
            });
        }
    }

    private void applyFilterAndSort() {
        List<MatchedUser> filtered = new ArrayList<>();
        for (MatchedUser user : fullList) {
            if (!selectedGender.equals("ALL") && !user.getGender().equalsIgnoreCase(selectedGender)) {
                continue;
            }
            if (!searchQuery.isEmpty() && !user.getName().toLowerCase(Locale.ROOT).contains(searchQuery)) {
                continue;
            }
            filtered.add(user);
        }

        if (sortByAge) {
            filtered.sort((a, b) -> Integer.compare(a.getAge(), b.getAge()));
        } else {
            filtered.sort((a, b) -> Long.compare(b.getMatchDateMillis(), a.getMatchDateMillis()));
        }

        adapter.submitList(filtered);
        tvMatchedUsersCountSummary.setText("Hiển thị " + filtered.size() + " / " + fullList.size() + " người đã Match");
    }

    // ------------------------------------------------------------- ADAPTER

    private static class MatchedUserAdapter extends ListAdapter<MatchedUser, MatchedUserViewHolder> {

        protected MatchedUserAdapter() {
            super(DIFF_CALLBACK);
        }

        private static final DiffUtil.ItemCallback<MatchedUser> DIFF_CALLBACK = new DiffUtil.ItemCallback<MatchedUser>() {
            @Override
            public boolean areItemsTheSame(@NonNull MatchedUser oldItem, @NonNull MatchedUser newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull MatchedUser oldItem, @NonNull MatchedUser newItem) {
                return oldItem.getName().equals(newItem.getName()) && oldItem.getAge() == newItem.getAge();
            }
        };

        @NonNull
        @Override
        public MatchedUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_matched_user, parent, false);
            return new MatchedUserViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MatchedUserViewHolder holder, int position) {
            holder.bind(getItem(position));
        }
    }

    private static class MatchedUserViewHolder extends RecyclerView.ViewHolder {
        private final FrameLayout frameInitialsAvatar;
        private final TextView tvInitials, tvMatchedName, tvMatchedSubInfo, tvMatchedLocationInterests, tvMatchedDate;

        MatchedUserViewHolder(@NonNull View itemView) {
            super(itemView);
            frameInitialsAvatar = itemView.findViewById(R.id.frameInitialsAvatar);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvMatchedName = itemView.findViewById(R.id.tvMatchedName);
            tvMatchedSubInfo = itemView.findViewById(R.id.tvMatchedSubInfo);
            tvMatchedLocationInterests = itemView.findViewById(R.id.tvMatchedLocationInterests);
            tvMatchedDate = itemView.findViewById(R.id.tvMatchedDate);
        }

        void bind(MatchedUser user) {
            tvInitials.setText(user.getInitials());
            tvMatchedName.setText(user.getName());
            tvMatchedSubInfo.setText(user.getAge() + " tuổi · " + user.getMajor() + " · Năm " + user.getAcademicYear());

            StringBuilder sbInterests = new StringBuilder("📍 " + user.getLocation() + " · ");
            if (user.getInterests() != null && !user.getInterests().isEmpty()) {
                for (int i = 0; i < Math.min(2, user.getInterests().size()); i++) {
                    sbInterests.append(user.getInterests().get(i));
                    if (i < Math.min(2, user.getInterests().size()) - 1) sbInterests.append(", ");
                }
            }
            tvMatchedLocationInterests.setText(sbInterests.toString());

            // Đặt màu avatar theo giới tính: Nam = blue, Nữ = pink, Khác = purple
            int bgBgColor = "Nam".equals(user.getGender()) ? Color.parseColor("#2196F3") :
                    ("Nữ".equals(user.getGender()) ? Color.parseColor("#FF4081") : Color.parseColor("#7F3DFF"));

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(bgBgColor);
            frameInitialsAvatar.setBackground(drawable);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
            tvMatchedDate.setText(sdf.format(new Date(user.getMatchDateMillis())));
        }
    }
}
