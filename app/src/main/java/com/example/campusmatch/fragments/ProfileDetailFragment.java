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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.campusmatch.ChatActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.data.BlockManager;
import com.example.campusmatch.data.LikeManager;
import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.models.UserProfile;
import com.example.campusmatch.utils.AuthGate;
import com.example.campusmatch.utils.SafetyHelper;

import java.util.List;

public class ProfileDetailFragment extends Fragment {

    private static final String ARG_PROFILE = "arg_user_profile";

    private UserProfile profile;

    private ImageView btnBack, ivDetailImage;
    private TextView tvDetailName, tvDetailMajor, tvBio, labelInterests, labelActivity, tvPhotoCount;
    private Button btnSendLove, btnReportUser, btnBlockUser;

    private View detailIndicatorBar1, detailIndicatorBar2, detailIndicatorBar3;
    private View viewDetailTapLeft, viewDetailTapRight;

    private int currentPhotoIndex = 0;

    public static ProfileDetailFragment newInstance(UserProfile profile) {
        ProfileDetailFragment fragment = new ProfileDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PROFILE, profile);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null && getArguments().containsKey(ARG_PROFILE)) {
            profile = (UserProfile) getArguments().getSerializable(ARG_PROFILE);
        }

        if (profile == null) {
            profile = MockDataProvider.getSampleProfiles().get(0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile_detail, container, false);

        btnBack = view.findViewById(R.id.btnBack);
        ivDetailImage = view.findViewById(R.id.ivDetailImage);
        tvDetailName = view.findViewById(R.id.tvDetailName);
        tvDetailMajor = view.findViewById(R.id.tvDetailMajor);
        tvBio = view.findViewById(R.id.tvBio);
        labelInterests = view.findViewById(R.id.labelInterests);
        labelActivity = view.findViewById(R.id.labelActivity);
        tvPhotoCount = view.findViewById(R.id.tvPhotoCount);
        btnSendLove = view.findViewById(R.id.btnSendLove);
        btnReportUser = view.findViewById(R.id.btnReportUser);
        btnBlockUser = view.findViewById(R.id.btnBlockUser);

        detailIndicatorBar1 = view.findViewById(R.id.detailIndicatorBar1);
        detailIndicatorBar2 = view.findViewById(R.id.detailIndicatorBar2);
        detailIndicatorBar3 = view.findViewById(R.id.detailIndicatorBar3);

        viewDetailTapLeft = view.findViewById(R.id.viewDetailTapLeft);
        viewDetailTapRight = view.findViewById(R.id.viewDetailTapRight);

        bindProfileData();

        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        btnSendLove.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), () -> onSendLoveClicked()));

        if (btnReportUser != null) {
            btnReportUser.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), () -> showReportDialog()));
        }

        if (btnBlockUser != null) {
            btnBlockUser.setOnClickListener(v -> AuthGate.requireLogin(requireContext(), () -> showBlockDialog()));
        }

        viewDetailTapLeft.setOnClickListener(v -> previousPhoto());
        viewDetailTapRight.setOnClickListener(v -> nextPhoto());

        return view;
    }

    private void showReportDialog() {
        SafetyHelper.showReportDialog(requireContext(), profile);
    }

    private void onSendLoveClicked() {
        Context context = getContext();
        if (context == null) return;

        if (LikeManager.isMatched(context, profile.getId())) {
            openChat();
            return;
        }

        LikeManager.Result result = LikeManager.likeProfile(context, profile, false);
        if (result == LikeManager.Result.MATCHED) {
            Toast.makeText(context, "💕 It's a Match với " + profile.getName() + "!", Toast.LENGTH_SHORT).show();
            updateLoveButton();
            openChat();
        } else {
            Toast.makeText(context, "💖 Đã gửi lượt thích tới " + profile.getName(), Toast.LENGTH_SHORT).show();
            updateLoveButton();
        }
    }

    private void openChat() {
        Intent intent = new Intent(getActivity(), ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_PARTNER_PROFILE, profile);
        startActivity(intent);
    }

    /** Nút phản ánh đúng trạng thái: chưa thích / đã gửi lượt thích / đã Match. */
    private void updateLoveButton() {
        Context context = getContext();
        if (context == null || btnSendLove == null) return;

        if (LikeManager.isMatched(context, profile.getId())) {
            btnSendLove.setText("💬 Nhắn tin");
            btnSendLove.setEnabled(true);
        } else if (LikeManager.hasLiked(context, profile.getId())) {
            btnSendLove.setText("Đã gửi lượt thích ✓");
            btnSendLove.setEnabled(false);
        } else {
            btnSendLove.setText("💖 Gửi lời thích");
            btnSendLove.setEnabled(true);
        }
    }

    private void showBlockDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("🚫 Chặn tài khoản " + profile.getName())
                .setMessage("Bạn có chắc chắn muốn chặn người dùng này? Họ sẽ không thể gửi tin nhắn hay xem profile của bạn nữa.")
                .setPositiveButton("Chặn ngay", (dialog, which) -> {
                    BlockManager.blockUser(getContext(), profile.getId());
                    Toast.makeText(getContext(), "Đã chặn người dùng " + profile.getName() + " thành công!", Toast.LENGTH_SHORT).show();
                    if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                        getParentFragmentManager().popBackStack();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void bindProfileData() {
        if (profile == null) return;

        currentPhotoIndex = 0;

        tvDetailName.setText(profile.getFormattedNameAge());
        tvDetailMajor.setText("🏢 " + profile.getMajor() + " (" + profile.getSchool() + ")");
        tvBio.setText(profile.getBio());

        if (profile.getInterests() != null && !profile.getInterests().isEmpty()) {
            StringBuilder sb = new StringBuilder("💜 Sở thích: ");
            for (String interest : profile.getInterests()) {
                sb.append(interest).append("   ");
            }
            labelInterests.setText(sb.toString());
        }

        labelActivity.setText("🎓 " + profile.getSchool());

        updateLoveButton();
        updatePhotoDisplay();
    }

    private void updatePhotoDisplay() {
        if (profile == null) return;

        List<Integer> photos = profile.getPhotoDrawableResList();
        if (photos != null && !photos.isEmpty()) {
            if (currentPhotoIndex >= photos.size()) currentPhotoIndex = photos.size() - 1;
            if (currentPhotoIndex < 0) currentPhotoIndex = 0;

            ivDetailImage.setImageResource(photos.get(currentPhotoIndex));

            if (tvPhotoCount != null) {
                tvPhotoCount.setText((currentPhotoIndex + 1) + "/" + photos.size());
            }

            int indicatorSegment = (currentPhotoIndex * 3) / Math.max(photos.size(), 1);
            if (detailIndicatorBar1 != null) detailIndicatorBar1.setAlpha(indicatorSegment == 0 ? 1.0f : 0.35f);
            if (detailIndicatorBar2 != null) detailIndicatorBar2.setAlpha(indicatorSegment == 1 ? 1.0f : 0.35f);
            if (detailIndicatorBar3 != null) detailIndicatorBar3.setAlpha(indicatorSegment >= 2 ? 1.0f : 0.35f);
        }
    }

    private void previousPhoto() {
        if (currentPhotoIndex > 0) {
            currentPhotoIndex--;
            updatePhotoDisplay();
        }
    }

    private void nextPhoto() {
        if (profile == null) return;

        List<Integer> photos = profile.getPhotoDrawableResList();
        if (photos != null && currentPhotoIndex < photos.size() - 1) {
            currentPhotoIndex++;
            updatePhotoDisplay();
        }
    }
}
