package com.example.campusmatch;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.campusmatch.data.MockDataProvider;
import com.example.campusmatch.models.UserProfile;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private EditText etOnboardAge, etOnboardLocation, etOnboardSchool, etOnboardMajor, etOnboardBio;
    private ChipGroup chipGroupInterests;
    private UserProfile myProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        etOnboardAge = findViewById(R.id.etOnboardAge);
        etOnboardLocation = findViewById(R.id.etOnboardLocation);
        etOnboardSchool = findViewById(R.id.etOnboardSchool);
        etOnboardMajor = findViewById(R.id.etOnboardMajor);
        etOnboardBio = findViewById(R.id.etOnboardBio);
        chipGroupInterests = findViewById(R.id.chipGroupInterests);
        Button btnOnboardSubmit = findViewById(R.id.btnOnboardSubmit);

        myProfile = MockDataProvider.getMyProfile(this);
        populateExistingData();

        btnOnboardSubmit.setOnClickListener(v -> saveAndProceed());
    }

    private void populateExistingData() {
        if (myProfile == null) return;
        if (myProfile.getAge() > 0) {
            etOnboardAge.setText(String.valueOf(myProfile.getAge()));
        }
        if (myProfile.getLocation() != null) {
            etOnboardLocation.setText(myProfile.getLocation());
        }
        if (myProfile.getSchool() != null) {
            etOnboardSchool.setText(myProfile.getSchool());
        }
        if (myProfile.getMajor() != null) {
            etOnboardMajor.setText(myProfile.getMajor());
        }
        if (myProfile.getBio() != null) {
            etOnboardBio.setText(myProfile.getBio());
        }

        List<String> interests = myProfile.getInterests();
        if (interests != null && chipGroupInterests != null) {
            int count = chipGroupInterests.getChildCount();
            for (int i = 0; i < count; i++) {
                android.view.View child = chipGroupInterests.getChildAt(i);
                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    String chipText = chip.getText().toString();
                    for (String interest : interests) {
                        if (chipText.contains(interest)) {
                            chip.setChecked(true);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void saveAndProceed() {
        String ageStr = etOnboardAge.getText().toString().trim();
        String location = etOnboardLocation.getText().toString().trim();
        String school = etOnboardSchool.getText().toString().trim();
        String major = etOnboardMajor.getText().toString().trim();
        String bio = etOnboardBio.getText().toString().trim();

        if (TextUtils.isEmpty(ageStr) || TextUtils.isEmpty(location)) {
            Toast.makeText(this, "Vui lòng nhập Tuổi và Nơi ở", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            etOnboardAge.setError("Tuổi phải là số hợp lệ");
            return;
        }

        if (age < 18 || age > 99) {
            etOnboardAge.setError("CampusMatch dành cho sinh viên từ 18-99 tuổi");
            return;
        }

        List<String> selectedInterests = new ArrayList<>();
        if (chipGroupInterests != null) {
            List<Integer> checkedIds = chipGroupInterests.getCheckedChipIds();
            for (int id : checkedIds) {
                Chip chip = findViewById(id);
                if (chip != null) {
                    selectedInterests.add(chip.getText().toString());
                }
            }
        }

        if (myProfile == null) {
            myProfile = new UserProfile("my_id", "Tôi", age, location, school, major, bio, new ArrayList<>(), 95, R.drawable.ic_campus_logo, true);
        }

        myProfile.setAge(age);
        myProfile.setLocation(location);
        myProfile.setSchool(school);
        myProfile.setMajor(major);
        myProfile.setBio(bio);
        if (!selectedInterests.isEmpty()) {
            myProfile.setInterests(selectedInterests);
        }

        MockDataProvider.saveMyProfile(this, myProfile);

        Toast.makeText(this, "Thiết lập hồ sơ thành công! Chào mừng bạn đến với CampusMatch 🎉", Toast.LENGTH_LONG).show();

        Intent intent = new Intent(OnboardingActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
