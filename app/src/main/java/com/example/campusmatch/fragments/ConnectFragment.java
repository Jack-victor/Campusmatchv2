package com.example.campusmatch.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusmatch.ChatActivity;
import com.example.campusmatch.LoginActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.SessionManager;
import com.example.campusmatch.adapters.PendingLikeAdapter;
import com.example.campusmatch.data.BlockManager;
import com.example.campusmatch.data.LikeManager;
import com.example.campusmatch.models.UserProfile;
import android.widget.TextView;

import java.util.Iterator;
import java.util.List;

public class ConnectFragment extends Fragment {

    private RecyclerView rvPendingLikes;
    private LinearLayout layoutNoPendingLikes;

    private PendingLikeAdapter pendingLikeAdapter;
    private List<UserProfile> pendingLikesList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_connect, container, false);

        rvPendingLikes = view.findViewById(R.id.rvPendingLikes);
        layoutNoPendingLikes = view.findViewById(R.id.layoutNoPendingLikes);

        Context context = requireContext();
        SessionManager session = new SessionManager(context);

        if (session.isGuest()) {
            rvPendingLikes.setVisibility(View.GONE);
            layoutNoPendingLikes.setVisibility(View.VISIBLE);

            TextView tvIcon = view.findViewById(R.id.tvEmptyConnectIcon);
            TextView tvTitle = view.findViewById(R.id.tvEmptyConnectTitle);
            TextView tvHint = view.findViewById(R.id.tvEmptyConnectHint);
            View btnLogin = view.findViewById(R.id.btnConnectLogin);

            if (tvIcon != null) tvIcon.setText("🔒");
            if (tvTitle != null) tvTitle.setText("Đăng nhập để xem lượt thích");
            if (tvHint != null) tvHint.setText("Bạn chưa đăng nhập. Đăng nhập ngay để biết ai đã thích bạn và kết nối nhé!");
            if (btnLogin != null) {
                btnLogin.setVisibility(View.VISIBLE);
                btnLogin.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoginActivity.class)));
            }
            return view;
        }

        // Chỉ hiện người đã thích bạn mà bạn chưa Match / chưa từ chối, và chưa bị chặn
        pendingLikesList = LikeManager.getPendingLikes(context);
        Iterator<UserProfile> it = pendingLikesList.iterator();
        while (it.hasNext()) {
            if (BlockManager.isUserBlocked(context, it.next().getId())) {
                it.remove();
            }
        }

        setupRecyclerView();

        return view;
    }

    private void setupRecyclerView() {
        if (pendingLikesList.isEmpty()) {
            rvPendingLikes.setVisibility(View.GONE);
            layoutNoPendingLikes.setVisibility(View.VISIBLE);
            return;
        }

        rvPendingLikes.setVisibility(View.VISIBLE);
        layoutNoPendingLikes.setVisibility(View.GONE);

        pendingLikeAdapter = new PendingLikeAdapter(pendingLikesList, new PendingLikeAdapter.OnPendingLikeInteractionListener() {
            @Override
            public void onProfileClick(UserProfile profile) {
                openProfileDetail(profile);
            }

            @Override
            public void onLikeBackClick(UserProfile profile, int position) {
                Context context = getContext();
                if (context == null) return;

                // Người này đã thích bạn trước, nên thích lại là Match (được lưu lại)
                LikeManager.likeBack(context, profile);
                Toast.makeText(context, "💕 It's a Match với " + profile.getName() + "!", Toast.LENGTH_SHORT).show();

                pendingLikeAdapter.removeItem(position);
                checkEmptyState();

                Intent intent = new Intent(getActivity(), ChatActivity.class);
                intent.putExtra(ChatActivity.EXTRA_PARTNER_PROFILE, profile);
                startActivity(intent);
            }

            @Override
            public void onPassClick(UserProfile profile, int position) {
                Context context = getContext();
                if (context == null) return;

                LikeManager.declinePending(context, profile.getId());
                Toast.makeText(context, "Đã bỏ qua " + profile.getName(), Toast.LENGTH_SHORT).show();

                pendingLikeAdapter.removeItem(position);
                checkEmptyState();
            }
        });

        rvPendingLikes.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPendingLikes.setAdapter(pendingLikeAdapter);
    }

    private void checkEmptyState() {
        if (pendingLikesList.isEmpty()) {
            rvPendingLikes.setVisibility(View.GONE);
            layoutNoPendingLikes.setVisibility(View.VISIBLE);
        }
    }

    private void openProfileDetail(UserProfile profile) {
        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, ProfileDetailFragment.newInstance(profile))
                .addToBackStack(null)
                .commit();
    }
}
