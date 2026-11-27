package com.example.campusmatch.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.campusmatch.ChangePasswordActivity;
import com.example.campusmatch.EditProfileActivity;
import com.example.campusmatch.LoginActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.SessionManager;
import com.example.campusmatch.data.FirebaseRepository;
import com.example.campusmatch.data.LikeManager;
import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.models.UserProfile;
import com.example.campusmatch.utils.ImageStore;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;

public class MyProfileFragment extends Fragment {

    private ShapeableImageView ivMyAvatar;
    private TextView tvStatLikes, tvStatMatches, tvStatComplete;
    private TextView tvMyNameAge, tvMyMajorSchool, tvMyLocation, tvMyBio, tvMyInterests, tvManagePhotos;
    private Button btnEditProfile, btnChangePass, btnLogout;

    private ImageView ivMyPhoto1, ivMyPhoto2, ivMyPhoto3;
    private MaterialCardView cardMyPhoto1, cardMyPhoto2, cardMyPhoto3;

    private SessionManager sessionManager;
    private UserProfile myProfile;

    private int selectedPhotoTarget = 0; // 0: Photo1, 1: Photo2, 2: Photo3

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null || getContext() == null) return;

                final int target = selectedPhotoTarget;
                // Sao chép ảnh vào bộ nhớ riêng của app để không mất quyền đọc sau khi khởi động lại
                ImageStore.saveCopy(requireContext(), uri, "gallery" + target, new ImageStore.Callback() {
                    @Override
                    public void onSaved(String fileUri) {
                        if (!isAdded() || myProfile == null) return;

                        List<String> customPhotos = myProfile.getCustomPhotoUriList();
                        customPhotos = customPhotos == null ? new ArrayList<>() : new ArrayList<>(customPhotos);
                        while (customPhotos.size() <= target) {
                            customPhotos.add(fileUri);
                        }
                        customPhotos.set(target, fileUri);

                        myProfile.setCustomPhotoUriList(customPhotos);
                        MockDataProvider.saveMyProfile(requireContext(), myProfile);

                        Toast.makeText(getContext(), "Đã tải ảnh lên bộ sưu tập thành công! 📸", Toast.LENGTH_SHORT).show();
                        loadAndDisplayMyProfile();
                    }

                    @Override
                    public void onError() {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Không đọc được ảnh này, hãy chọn ảnh khác", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_profile, container, false);

        ivMyAvatar = view.findViewById(R.id.ivMyAvatar);
        tvStatLikes = view.findViewById(R.id.tvStatLikes);
        tvStatMatches = view.findViewById(R.id.tvStatMatches);
        tvStatComplete = view.findViewById(R.id.tvStatComplete);
        tvMyNameAge = view.findViewById(R.id.tvMyNameAge);
        tvMyMajorSchool = view.findViewById(R.id.tvMyMajorSchool);
        tvMyLocation = view.findViewById(R.id.tvMyLocation);
        tvMyBio = view.findViewById(R.id.tvMyBio);
        tvMyInterests = view.findViewById(R.id.tvMyInterests);
        tvManagePhotos = view.findViewById(R.id.tvManagePhotos);

        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnChangePass = view.findViewById(R.id.btnChangePass);
        btnLogout = view.findViewById(R.id.btnLogout);

        ivMyPhoto1 = view.findViewById(R.id.ivMyPhoto1);
        ivMyPhoto2 = view.findViewById(R.id.ivMyPhoto2);
        ivMyPhoto3 = view.findViewById(R.id.ivMyPhoto3);

        cardMyPhoto1 = view.findViewById(R.id.cardMyPhoto1);
        cardMyPhoto2 = view.findViewById(R.id.cardMyPhoto2);
        cardMyPhoto3 = view.findViewById(R.id.cardMyPhoto3);

        sessionManager = new SessionManager(requireContext());

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        if (btnChangePass != null) {
            btnChangePass.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ChangePasswordActivity.class);
                startActivity(intent);
            });
        }

        btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Xác nhận đăng xuất")
                    .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        FirebaseRepository.getInstance(requireContext()).signOut();
                        sessionManager.logout();
                        Toast.makeText(getContext(), "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show();
                        // Đăng xuất xong về MainActivity ở chế độ khách
                        Intent intent = new Intent(getActivity(), com.example.campusmatch.MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        if (getActivity() != null) {
                            getActivity().finish();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        View.OnClickListener pickPhotoClickListener = v -> {
            int id = v.getId();
            if (id == R.id.cardMyPhoto1) selectedPhotoTarget = 0;
            else if (id == R.id.cardMyPhoto2) selectedPhotoTarget = 1;
            else if (id == R.id.cardMyPhoto3) selectedPhotoTarget = 2;
            else selectedPhotoTarget = 0;

            photoPickerLauncher.launch("image/*");
        };

        if (tvManagePhotos != null) tvManagePhotos.setOnClickListener(pickPhotoClickListener);
        if (cardMyPhoto1 != null) cardMyPhoto1.setOnClickListener(pickPhotoClickListener);
        if (cardMyPhoto2 != null) cardMyPhoto2.setOnClickListener(pickPhotoClickListener);
        if (cardMyPhoto3 != null) cardMyPhoto3.setOnClickListener(pickPhotoClickListener);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAndDisplayMyProfile();
    }

    private void loadAndDisplayMyProfile() {
        if (getContext() == null) return;

        View guestView = getView() != null ? getView().findViewById(R.id.layoutGuestProfile) : null;
        View mainContent1 = getView() != null ? getView().findViewById(R.id.ivMyAvatar) : null;
        View mainContent2 = getView() != null ? getView().findViewById(R.id.tvMyNameAge) : null;
        View mainContent3 = getView() != null ? getView().findViewById(R.id.tvMyMajorSchool) : null;
        View mainContent4 = getView() != null ? getView().findViewById(R.id.tvMyLocation) : null;
        View mainContent5 = getView() != null ? getView().findViewById(R.id.layoutStats) : null;
        View mainContent6 = getView() != null ? getView().findViewById(R.id.layoutBioCard) : null;
        View mainContent7 = getView() != null ? getView().findViewById(R.id.layoutGalleryCard) : null;
        View mainContent8 = getView() != null ? getView().findViewById(R.id.layoutActionsContainer) : null;

        if (sessionManager.isGuest()) {
            int guestVis = View.GONE;
            int showGuest = View.VISIBLE;
            if (mainContent1 != null) mainContent1.setVisibility(guestVis);
            if (mainContent2 != null) mainContent2.setVisibility(guestVis);
            if (mainContent3 != null) mainContent3.setVisibility(guestVis);
            if (mainContent4 != null) mainContent4.setVisibility(guestVis);
            if (mainContent5 != null) mainContent5.setVisibility(guestVis);
            if (mainContent6 != null) mainContent6.setVisibility(guestVis);
            if (mainContent7 != null) mainContent7.setVisibility(guestVis);
            if (mainContent8 != null) mainContent8.setVisibility(guestVis);

            if (guestView != null) {
                guestView.setVisibility(showGuest);
                View btnLogin = guestView.findViewById(R.id.btnProfileLogin);
                if (btnLogin != null) {
                    btnLogin.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoginActivity.class)));
                }
            }
            return;
        }

        if (guestView != null) guestView.setVisibility(View.GONE);
        if (mainContent1 != null) mainContent1.setVisibility(View.VISIBLE);
        if (mainContent2 != null) mainContent2.setVisibility(View.VISIBLE);
        if (mainContent3 != null) mainContent3.setVisibility(View.VISIBLE);
        if (mainContent4 != null) mainContent4.setVisibility(View.VISIBLE);
        if (mainContent5 != null) mainContent5.setVisibility(View.VISIBLE);
        if (mainContent6 != null) mainContent6.setVisibility(View.VISIBLE);
        if (mainContent7 != null) mainContent7.setVisibility(View.VISIBLE);
        if (mainContent8 != null) mainContent8.setVisibility(View.VISIBLE);

        myProfile = MockDataProvider.getMyProfile(requireContext());

        tvStatLikes.setText(String.valueOf(LikeManager.countLikesReceived(requireContext())));
        tvStatMatches.setText(String.valueOf(LikeManager.countMatches(requireContext())));
        tvStatComplete.setText(computeCompleteness(myProfile) + "%");

        tvMyNameAge.setText(myProfile.getFormattedNameAge());
        tvMyMajorSchool.setText(myProfile.getMajor() + " - " + myProfile.getSchool());
        tvMyLocation.setText("📍 " + myProfile.getLocation());
        tvMyBio.setText(myProfile.getBio());

        if (myProfile.getCustomAvatarUri() != null) {
            try {
                ivMyAvatar.setImageURI(Uri.parse(myProfile.getCustomAvatarUri()));
            } catch (Exception e) {
                ivMyAvatar.setImageResource(myProfile.getAvatarDrawableRes());
            }
        } else {
            ivMyAvatar.setImageResource(myProfile.getAvatarDrawableRes());
        }

        // Display Custom Photo Gallery
        List<String> customPhotos = myProfile.getCustomPhotoUriList();
        if (customPhotos != null && !customPhotos.isEmpty()) {
            if (customPhotos.size() > 0) {
                try { ivMyPhoto1.setImageURI(Uri.parse(customPhotos.get(0))); } catch (Exception ignored) {}
            }
            if (customPhotos.size() > 1) {
                try { ivMyPhoto2.setImageURI(Uri.parse(customPhotos.get(1))); } catch (Exception ignored) {}
            }
            if (customPhotos.size() > 2) {
                try { ivMyPhoto3.setImageURI(Uri.parse(customPhotos.get(2))); } catch (Exception ignored) {}
            }
        }

        if (myProfile.getInterests() != null && !myProfile.getInterests().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String interest : myProfile.getInterests()) {
                sb.append(interest.trim()).append("   ");
            }
            tvMyInterests.setText(sb.toString().trim());
        }
    }

    private static boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** Tỷ lệ hoàn thiện hồ sơ tính từ 9 mục thực tế (không còn là số cố định). */
    private static int computeCompleteness(UserProfile p) {
        int filled = 0;
        if (notEmpty(p.getName())) filled++;
        if (p.getAge() > 0) filled++;
        if (notEmpty(p.getLocation())) filled++;
        if (notEmpty(p.getSchool())) filled++;
        if (notEmpty(p.getMajor())) filled++;
        if (notEmpty(p.getBio())) filled++;
        if (p.getInterests() != null && !p.getInterests().isEmpty()) filled++;
        if (p.getCustomAvatarUri() != null) filled++;
        if (p.getCustomPhotoUriList() != null && !p.getCustomPhotoUriList().isEmpty()) filled++;
        return Math.round(filled * 100f / 9f);
    }
}
