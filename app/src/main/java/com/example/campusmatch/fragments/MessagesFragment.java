package com.example.campusmatch.fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusmatch.ChatActivity;
import com.example.campusmatch.LoginActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.SessionManager;
import com.example.campusmatch.adapters.ConversationAdapter;
import com.example.campusmatch.data.BlockManager;
import com.example.campusmatch.data.ChatRepository;
import com.example.campusmatch.data.LikeManager;
import com.example.campusmatch.models.ChatMessage;
import com.example.campusmatch.models.Conversation;
import com.example.campusmatch.models.UserProfile;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessagesFragment extends Fragment {

    private RecyclerView rvConversations;
    private LinearLayout layoutMatchesContainer;
    private TextView tvLabelNewMatches, tvLabelRecentConversations;
    private View scrollNewMatches;

    private ConversationAdapter conversationAdapter;
    private final List<Conversation> conversationList = new ArrayList<>();

    /** Cặp (cuộc trò chuyện, thời điểm tin nhắn cuối) để sắp xếp mới nhất lên đầu. */
    private static class Row {
        final Conversation conversation;
        final long lastTime;

        Row(Conversation conversation, long lastTime) {
            this.conversation = conversation;
            this.lastTime = lastTime;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_messages, container, false);

        rvConversations = view.findViewById(R.id.rvConversations);
        layoutMatchesContainer = view.findViewById(R.id.layoutMatchesContainer);
        scrollNewMatches = view.findViewById(R.id.scrollNewMatches);
        tvLabelNewMatches = view.findViewById(R.id.tvLabelNewMatches);
        tvLabelRecentConversations = view.findViewById(R.id.tvLabelRecentConversations);

        conversationAdapter = new ConversationAdapter(conversationList, conversation -> openChat(conversation.getPartnerProfile()));
        rvConversations.setLayoutManager(new LinearLayoutManager(getContext()));
        rvConversations.setAdapter(conversationAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() == null) return;

        SessionManager session = new SessionManager(requireContext());
        View guestView = getView() != null ? getView().findViewById(R.id.layoutGuestMessages) : null;
        if (session.isGuest()) {
            if (guestView != null) {
                guestView.setVisibility(View.VISIBLE);
                View btnLogin = guestView.findViewById(R.id.btnMessagesLogin);
                if (btnLogin != null) {
                    btnLogin.setOnClickListener(v -> startActivity(new Intent(getActivity(), LoginActivity.class)));
                }
            }
            if (tvLabelNewMatches != null) tvLabelNewMatches.setVisibility(View.GONE);
            if (scrollNewMatches != null) scrollNewMatches.setVisibility(View.GONE);
            if (tvLabelRecentConversations != null) tvLabelRecentConversations.setVisibility(View.GONE);
            if (rvConversations != null) rvConversations.setVisibility(View.GONE);
        } else {
            if (guestView != null) guestView.setVisibility(View.GONE);
            if (tvLabelNewMatches != null) tvLabelNewMatches.setVisibility(View.VISIBLE);
            if (tvLabelRecentConversations != null) tvLabelRecentConversations.setVisibility(View.VISIBLE);
            if (rvConversations != null) rvConversations.setVisibility(View.VISIBLE);
            refresh();
        }
    }

    private void refresh() {
        Context context = getContext();
        if (context == null) return;

        String owner = new SessionManager(context).getUserKey();
        ChatRepository chatRepository = ChatRepository.getInstance(context);

        List<UserProfile> matches = new ArrayList<>();
        for (UserProfile profile : LikeManager.getMatchedProfiles(context)) {
            if (!BlockManager.isUserBlocked(context, profile.getId())) {
                matches.add(profile);
            }
        }

        // --- Hàng Match mới
        layoutMatchesContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(context);
        for (UserProfile profile : matches) {
            View item = inflater.inflate(R.layout.item_match_avatar, layoutMatchesContainer, false);
            ((ShapeableImageView) item.findViewById(R.id.ivMatchAvatar)).setImageResource(profile.getAvatarDrawableRes());
            ((TextView) item.findViewById(R.id.tvMatchName)).setText(profile.getName());
            item.setOnClickListener(v -> openChat(profile));
            layoutMatchesContainer.addView(item);
        }
        boolean hasMatches = !matches.isEmpty();
        scrollNewMatches.setVisibility(hasMatches ? View.VISIBLE : View.GONE);
        tvLabelNewMatches.setText(hasMatches
                ? "💕 Matches mới nhất"
                : "💕 Chưa có Match nào, hãy thả tim ở tab Khám phá!");

        // --- Danh sách trò chuyện: chỉ những Match đã có tin nhắn
        List<Row> rows = new ArrayList<>();
        for (UserProfile profile : matches) {
            ChatMessage last = chatRepository.getLastMessage(owner, profile.getId());
            if (last == null) continue;

            String preview = (last.isSentByMe() ? "Bạn: " : "") + last.getText();
            boolean unread = chatRepository.hasUnread(owner, profile.getId());
            Conversation conversation = new Conversation(profile.getId(), profile, preview, formatTime(last.getCreatedAt()), unread);
            rows.add(new Row(conversation, last.getCreatedAt()));
        }
        Collections.sort(rows, (a, b) -> Long.compare(b.lastTime, a.lastTime));

        List<Conversation> sorted = new ArrayList<>();
        for (Row row : rows) sorted.add(row.conversation);
        conversationAdapter.updateData(sorted);

        tvLabelRecentConversations.setText(sorted.isEmpty()
                ? "💬 Chưa có cuộc trò chuyện nào"
                : "💬 Tin nhắn gần đây");
    }

    private static String formatTime(long millis) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(millis);
        Calendar now = Calendar.getInstance();

        boolean sameDay = then.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
        if (sameDay) {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(millis));
        }

        now.add(Calendar.DAY_OF_YEAR, -1);
        boolean yesterday = then.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                && then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
        if (yesterday) return "Hôm qua";

        return new SimpleDateFormat("dd/MM", Locale.getDefault()).format(new Date(millis));
    }

    private void openChat(UserProfile partnerProfile) {
        Intent intent = new Intent(getActivity(), ChatActivity.class);
        intent.putExtra(ChatActivity.EXTRA_PARTNER_PROFILE, partnerProfile);
        startActivity(intent);
    }
}
