package com.example.campusmatch;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.campusmatch.data.FirebaseRepository;
import com.example.campusmatch.fragments.ConnectFragment;
import com.example.campusmatch.fragments.DiscoveryFragment;
import com.example.campusmatch.fragments.MessagesFragment;
import com.example.campusmatch.fragments.MyProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionManager session = new SessionManager(this);

        // Nếu có phiên cục bộ nhưng Firebase không còn người dùng thì xóa phiên (trở về chế độ khách)
        if (session.isLoggedIn() && FirebaseRepository.getInstance(this).getCurrentUser() == null) {
            session.logout();
        }

        bottomNavigationView = findViewById(R.id.bottomNavigation);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_discovery) {
                fragment = new DiscoveryFragment();
            } else if (id == R.id.nav_connect) {
                fragment = new ConnectFragment();
            } else if (id == R.id.nav_messages) {
                fragment = new MessagesFragment();
            } else if (id == R.id.nav_stats) {
                fragment = new com.example.campusmatch.fragments.StatsFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new MyProfileFragment();
            }

            if (fragment != null) {
                // Đang ở trang chi tiết hồ sơ (nằm trong back stack) thì thoát ra trước khi đổi tab
                getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                loadFragment(fragment);
                return true;
            }
            return false;
        });

        // Bấm lại đúng tab đang mở thì không tải lại
        bottomNavigationView.setOnItemReselectedListener(item -> { });

        // Mở màn hình lần đầu: đăng ký listener trước rồi mới chọn tab để Fragment hiển thị ngay (không bị màn hình trắng)
        if (savedInstanceState == null) {
            if (session.isGuest()) {
                bottomNavigationView.setSelectedItemId(R.id.nav_stats);
            } else {
                bottomNavigationView.setSelectedItemId(R.id.nav_discovery);
            }
        }
    }

    public void navigateToDiscoveryTab() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_discovery);
        }
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
