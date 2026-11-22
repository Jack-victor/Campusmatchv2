package com.example.campusmatch.data;

import java.io.Serializable;
import java.util.List;

/**
 * Lớp đại diện cho 1 hồ sơ người dùng trong số 250 người đã Match (Dữ liệu mô phỏng demo).
 */
public class MatchedUser implements Serializable {

    private final String id;
    private final String name;
    private final String gender; // "Nam", "Nữ", "Khác"
    private final int age; // 18 - 25
    private final String major;
    private final int academicYear; // 1 - 4
    private final String location;
    private final List<String> interests;
    private final int matchCount;
    private final int matchWeek; // 1 - 12 (Tuần 1 đến 12)
    private final long matchDateMillis;
    private final int matchHour; // 0 - 23

    public MatchedUser(String id, String name, String gender, int age, String major,
                       int academicYear, String location, List<String> interests,
                       int matchCount, int matchWeek, long matchDateMillis, int matchHour) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.major = major;
        this.academicYear = academicYear;
        this.location = location;
        this.interests = interests;
        this.matchCount = matchCount;
        this.matchWeek = matchWeek;
        this.matchDateMillis = matchDateMillis;
        this.matchHour = matchHour;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public int getAge() { return age; }
    public String getMajor() { return major; }
    public int getAcademicYear() { return academicYear; }
    public String getLocation() { return location; }
    public List<String> getInterests() { return interests; }
    public int getMatchCount() { return matchCount; }
    public int getMatchWeek() { return matchWeek; }
    public long getMatchDateMillis() { return matchDateMillis; }
    public int getMatchHour() { return matchHour; }

    public String getInitials() {
        if (name == null || name.trim().isEmpty()) return "CM";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[parts.length - 2].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
