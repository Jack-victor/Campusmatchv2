package com.example.campusmatch.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.campusmatch.ChatActivity;
import com.example.campusmatch.NotificationActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.SessionManager;
import com.example.campusmatch.data.BlockManager;
import com.example.campusmatch.data.LikeManager;
import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.models.UserProfile;
import com.example.campusmatch.utils.AuthGate;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class DiscoveryFragment extends Fragment {

    private MaterialCardView cardProfile;
    private ImageView ivProfile, btnFilter, btnRandomMatch, btnHeaderBack, btnPass, btnSuperLike, btnLike;
    private TextView tvProfileName, tvProfileDistance, tvProfileMajor, tvEmptyTitle, tvEmptyHint;

    private View indicatorBar1, indicatorBar2, indicatorBar3;
    private View viewTapLeft, viewTapRight;
    private LinearLayout layoutMinimalInfo, layoutEmptyState, layoutActions;
    private Button btnResetFilter;

    private DiscoveryFilterState filters;

    /** Hồ sơ còn lại sau khi loại người đã chặn / đã Like / Pass và áp bộ lọc; phần tử đầu là thẻ đang hiển thị. */
    private final List<UserProfile> filteredProfiles = new ArrayList<>();
    private boolean everythingSeen = false;
    private int currentPhotoIndex = 0;
    private int guestPassCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_discovery, container, false);

        filters = new ViewModelProvider(requireActivity()).get(DiscoveryFilterState.class);

        cardProfile = view.findViewById(R.id.cardProfile);
        ivProfile = view.findViewById(R.id.ivProfile);
        btnFilter = view.findViewById(R.id.btnFilter);
        btnRandomMatch = view.findViewById(R.id.btnRandomMatch);
        btnHeaderBack = view.findViewById(R.id.btnHeaderBack);
        btnPass = view.findViewById(R.id.btnPass);
        btnSuperLike = view.findViewById(R.id.btnSuperLike);
        btnLike = view.findViewById(R.id.btnLike);

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileDistance = view.findViewById(R.id.tvProfileDistance);
        tvProfileMajor = view.findViewById(R.id.tvProfileMajor);
        tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle);
        tvEmptyHint = view.findViewById(R.id.tvEmptyHint);

        indicatorBar1 = view.findViewById(R.id.indicatorBar1);
        indicatorBar2 = view.findViewById(R.id.indicatorBar2);
        indicatorBar3 = view.findViewById(R.id.indicatorBar3);

        viewTapLeft = view.findViewById(R.id.viewTapLeft);
        viewTapRight = view.findViewById(R.id.viewTapRight);

        layoutMinimalInfo = view.findViewById(R.id.layoutMinimalInfo);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        layoutActions = view.findViewById(R.id.layoutActions);
        btnResetFilter = view.findViewById(R.id.btnResetFilter);

        btnFilter.setOnClickListener(v -> showFilterDialog());
        btnRandomMatch.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), this::triggerRandomMatch));
        btnResetFilter.setOnClickListener(v -> resetFilters());

        View bannerGuestMode = view.findViewById(R.id.bannerGuestMode);
        if (bannerGuestMode != null) {
            SessionManager session = new SessionManager(requireContext());
            bannerGuestMode.setVisibility(session.isGuest() ? View.VISIBLE : View.GONE);
        }

        btnPass.setOnClickListener(v -> onPassClicked());
        btnSuperLike.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), () -> onLikeClicked(true)));
        btnLike.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), () -> onLikeClicked(false)));

        viewTapLeft.setOnClickListener(v -> previousPhoto());
        viewTapRight.setOnClickListener(v -> nextPhotoOrDetail());

        cardProfile.setOnClickListener(v -> openProfileDetail());
        layoutMinimalInfo.setOnClickListener(v -> openProfileDetail());
        tvProfileName.setOnClickListener(v -> openProfileDetail());
        tvProfileMajor.setOnClickListener(v -> openProfileDetail());

        btnHeaderBack.setOnClickListener(v -> startActivity(new Intent(getActivity(), NotificationActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Dựng lại danh sách mỗi lần quay lại (vd: vừa Like ở trang chi tiết thì hồ sơ đó không hiện nữa)
        applyFilters();
    }

    // ------------------------------------------------------------ FILTERING

    private void applyFilters() {
        Context context = getContext();
        if (context == null || filters == null) return;

        filteredProfiles.clear();
        int unseenCount = 0;

        for (UserProfile profile : MockDataProvider.getSampleProfiles()) {
            if (BlockManager.isUserBlocked(context, profile.getId())) continue;
            if (LikeManager.isActedOn(context, profile.getId())) continue;
            unseenCount++;

            boolean matchInterest = filters.interest.equals(DiscoveryFilterState.ALL);
            if (!matchInterest && profile.getInterests() != null) {
                for (String interest : profile.getInterests()) {
                    if (interest.toLowerCase().contains(filters.interest.toLowerCase())) {
                        matchInterest = true;
                        break;
                    }
                }
            }

            boolean matchLocation = filters.location.equals(DiscoveryFilterState.ALL);
            if (!matchLocation && profile.getLocation() != null) {
                matchLocation = profile.getLocation().toLowerCase().contains(filters.location.toLowerCase());
            }

            boolean matchAge = filters.ageRange.equals(DiscoveryFilterState.ALL);
            if (!matchAge) {
                int age = profile.getAge();
                if (filters.ageRange.equals("18 - 20 tuổi") && age >= 18 && age <= 20) {
                    matchAge = true;
                } else if (filters.ageRange.equals("21 - 23 tuổi") && age >= 21 && age <= 23) {
                    matchAge = true;
                }
            }

            if (matchInterest && matchLocation && matchAge) {
                filteredProfiles.add(profile);
            }
        }

        if (filters.sortByClosest) {
            filteredProfiles.sort((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()));
        }

        everythingSeen = unseenCount == 0;
        displayCurrentProfile();
    }

    private void resetFilters() {
        Context context = getContext();
        if (context == null) return;

        boolean reloadPassed = everythingSeen;
        filters.reset();
        if (reloadPassed) {
            // Hết hồ sơ mới: cho xem lại những người đã bỏ qua (người đã Like vẫn được giữ nguyên)
            LikeManager.clearPasses(context);
        }
        applyFilters();
        Toast.makeText(context, reloadPassed ? "Đã tải lại hồ sơ" : "Đã đặt lại bộ lọc", Toast.LENGTH_SHORT).show();
    }

    private void showFilterDialog() {
        String[] filterOptions = {"Lọc theo Sở thích", "Lọc theo Nơi ở", "Lọc theo Độ tuổi", "🔄 Đặt lại tất cả bộ lọc"};
        new AlertDialog.Builder(requireContext())
                .setTitle("⚙️ Chọn tiêu chí bộ lọc")
                .setItems(filterOptions, (dialog, which) -> {
                    if (which == 0) showInterestFilterPicker();
                    else if (which == 1) showLocationFilterPicker();
                    else if (which == 2) showAgeFilterPicker();
                    else if (which == 3) resetFilters();
                })
                .show();
    }

    private void showInterestFilterPicker() {
        String[] interests = {"Tất cả", "Cà phê", "Guitar", "Du lịch", "Coding", "Gym", "Vẽ tranh", "English"};
        new AlertDialog.Builder(requireContext())
                .setTitle("🎸 Chọn Sở thích")
                .setItems(interests, (dialog, which) -> {
                    filters.interest = interests[which];
                    applyFilters();
                })
                .show();
    }

    private void showLocationFilterPicker() {
        String[] locations = {"Tất cả", "Thủ Đức", "Quận 1", "Bình Thạnh", "Quận 3"};
        new AlertDialog.Builder(requireContext())
                .setTitle("📍 Chọn Nơi ở")
                .setItems(locations, (dialog, which) -> {
                    filters.location = locations[which];
                    applyFilters();
                })
                .show();
    }

    private void showAgeFilterPicker() {
        String[] ages = {"Tất cả", "18 - 20 tuổi", "21 - 23 tuổi"};
        new AlertDialog.Builder(requireContext())
                .setTitle("🎂 Chọn Độ tuổi")
                .setItems(ages, (dialog, which) -> {
                    filters.ageRange = ages[which];
                    applyFilters();
                })
                .show();
    }

    // ------------------------------------------------------------- ACTIONS

    @Nullable
    private UserProfile currentProfile() {
        return filteredProfiles.isEmpty() ? null : filteredProfiles.get(0);
    }

    private void onPassClicked() {
        UserProfile profile = currentProfile();
        Context context = getContext();
        if (profile == null || context == null) return;

        // Khách bỏ qua chỉ chuyển thẻ trong bộ nhớ; quẹt 2 lần hiện thông báo yêu cầu đăng nhập
        SessionManager session = new SessionManager(context);
        if (session.isGuest()) {
            guestPassCount++;
            advance();
            if (guestPassCount >= 2) {
                AuthGate.showLoginBottomSheet(
                        context,
                        "Đăng nhập để trải nghiệm thêm 🔒",
                        "Bạn đã dùng thử quẹt 2 hồ sơ. Hãy đăng nhập hoặc tạo tài khoản để tiếp tục thả tim, match và nhắn tin!"
                );
            }
        } else {
            LikeManager.pass(context, profile.getId());
            advance();
        }
    }

    private void onLikeClicked(boolean superLike) {
        UserProfile profile = currentProfile();
        Context context = getContext();
        if (profile == null || context == null) return;

        LikeManager.Result result = LikeManager.likeProfile(context, profile, superLike);
        advance();

        if (result == LikeManager.Result.MATCHED) {
            showMatchDialog(profile);
        } else {
            String prefix = superLike ? "⭐ Đã gửi Super Like tới " : "💖 Đã gửi lượt thích tới ";
            Toast.makeText(context, prefix + profile.getName(), Toast.LENGTH_SHORT).show();
        }
    }

    /** Chuyển sang hồ sơ kế tiếp (hồ sơ vừa xử lý đã bị loại khỏi danh sách). */
    private void advance() {
        if (!filteredProfiles.isEmpty()) {
            filteredProfiles.remove(0);
        }
        // Nếu danh sách trống, kiểm tra lại để biết là hết do bộ lọc hay đã xem hết hồ sơ
        if (filteredProfiles.isEmpty()) {
            applyFilters();
        } else {
            displayCurrentProfile();
        }
    }

    private void showMatchDialog(UserProfile profile) {
        Context context = getContext();
        if (context == null) return;

        new AlertDialog.Builder(context)
                .setTitle("💕 It's a Match!")
                .setMessage("Bạn và " + profile.getName() + " đã thích nhau. Nhắn tin làm quen ngay nhé!")
                .setPositiveButton("Nhắn tin", (dialog, which) -> {
                    Intent intent = new Intent(getActivity(), ChatActivity.class);
                    intent.putExtra(ChatActivity.EXTRA_PARTNER_PROFILE, profile);
                    startActivity(intent);
                })
                .setNegativeButton("Để sau", null)
                .show();
    }

    // -------------------------------------------------------------- DISPLAY

    private void displayCurrentProfile() {
        UserProfile profile = currentProfile();

        if (profile == null) {
            cardProfile.setVisibility(View.GONE);
            layoutMinimalInfo.setVisibility(View.GONE);
            layoutActions.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);

            if (everythingSeen) {
                tvEmptyTitle.setText("Bạn đã xem hết hồ sơ 🎉");
                tvEmptyHint.setText("Hãy quay lại sau để gặp thêm bạn mới, hoặc xem lại những hồ sơ bạn đã bỏ qua.");
                btnResetFilter.setText("Xem lại hồ sơ đã bỏ qua");
                Context context = getContext();
                boolean canRetry = context != null && LikeManager.hasPasses(context);
                btnResetFilter.setVisibility(canRetry ? View.VISIBLE : View.GONE);
            } else {
                tvEmptyTitle.setText("Không tìm thấy hồ sơ phù hợp");
                tvEmptyHint.setText("Thử mở rộng các tiêu chí bộ lọc về sở thích, nơi ở hoặc độ tuổi để tìm thêm bạn nhé!");
                btnResetFilter.setText("Đặt lại bộ lọc");
                btnResetFilter.setVisibility(View.VISIBLE);
            }
            return;
        }

        cardProfile.setVisibility(View.VISIBLE);
        layoutMinimalInfo.setVisibility(View.VISIBLE);
        layoutActions.setVisibility(View.VISIBLE);
        layoutEmptyState.setVisibility(View.GONE);

        currentPhotoIndex = 0;
        tvProfileName.setText(profile.getFormattedNameAge());
        tvProfileDistance.setText(profile.getFormattedDistance());
        tvProfileMajor.setText("🏢 " + profile.getMajor() + " (" + profile.getSchool() + ")");

        updatePhotoDisplay();
    }

    private void updatePhotoDisplay() {
        UserProfile profile = currentProfile();
        if (profile == null) return;

        List<Integer> photos = profile.getPhotoDrawableResList();
        if (photos != null && !photos.isEmpty()) {
            if (currentPhotoIndex >= photos.size()) currentPhotoIndex = photos.size() - 1;
            if (currentPhotoIndex < 0) currentPhotoIndex = 0;

            ivProfile.setImageResource(photos.get(currentPhotoIndex));

            indicatorBar1.setAlpha(currentPhotoIndex == 0 ? 1.0f : 0.35f);
            indicatorBar2.setAlpha(currentPhotoIndex == 1 ? 1.0f : 0.35f);
            indicatorBar3.setAlpha(currentPhotoIndex >= 2 ? 1.0f : 0.35f);
        }
    }

    private void previousPhoto() {
        if (currentPhotoIndex > 0) {
            currentPhotoIndex--;
            updatePhotoDisplay();
        }
    }

    private void nextPhotoOrDetail() {
        UserProfile profile = currentProfile();
        if (profile == null) return;

        List<Integer> photos = profile.getPhotoDrawableResList();
        if (photos != null && currentPhotoIndex < photos.size() - 1) {
            currentPhotoIndex++;
            updatePhotoDisplay();
        } else {
            openProfileDetail(); // đã xem hết ảnh -> mở chi tiết
        }
    }

    private void openProfileDetail() {
        UserProfile profile = currentProfile();
        if (profile == null) return;

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, ProfileDetailFragment.newInstance(profile))
                .addToBackStack(null)
                .commit();
    }

    private void triggerRandomMatch() {
        Context context = getContext();
        if (context == null) return;

        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(context);
        progressDialog.setMessage("⚡ Đang tìm kiếm bạn đồng hành ngẫu nhiên...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            if (!isAdded() || getContext() == null) {
                progressDialog.dismiss();
                return;
            }
            progressDialog.dismiss();

            List<UserProfile> samples = MockDataProvider.getSampleProfiles();
            if (samples == null || samples.isEmpty()) return;

            int randomIndex = new java.util.Random().nextInt(samples.size());
            UserProfile matchedProfile = samples.get(randomIndex);

            LikeManager.likeBack(context, matchedProfile);

            new AlertDialog.Builder(context)
                    .setTitle("⚡ Ghép đôi ngẫu nhiên thành công!")
                    .setMessage("Hệ thống đã tìm thấy " + matchedProfile.getName() + " (" + matchedProfile.getSchool() + "). Nhắn tin làm quen ngay nhé!")
                    .setPositiveButton("Nhắn tin ngay", (dialog, which) -> {
                        Intent intent = new Intent(getActivity(), ChatActivity.class);
                        intent.putExtra(ChatActivity.EXTRA_PARTNER_PROFILE, matchedProfile);
                        startActivity(intent);
                    })
                    .setNegativeButton("Tiếp tục khám phá", null)
                    .show();
        }, 1500L);
    }
}
