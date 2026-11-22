package com.example.campusmatch.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Sinh và quản lý đúng 250 bản ghi MatchedUser bằng java.util.Random với seed cố định (42L).
 * Mọi thống kê đều được tính toán động từ danh sách này.
 */
public class MatchAnalyticsProvider {

    private static List<MatchedUser> cachedList = null;

    private static final String[] LAST_NAMES = {"Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Đặng", "Bùi", "Đỗ", "Hồ", "Dương", "Lý"};
    private static final String[] MIDDLE_MALE = {"Văn", "Hữu", "Đức", "Minh", "Quang", "Tuấn", "Hoàng", "Gia", "Thành", "Đình"};
    private static final String[] MIDDLE_FEMALE = {"Thị", "Thảo", "Khánh", "Ngọc", "Thanh", "Mai", "Phương", "Ánh", "Bảo", "Trúc"};
    private static final String[] NAMES_MALE = {"Anh", "Bảo", "Cường", "Dũng", "Đạt", "Hải", "Hùng", "Huy", "Khoa", "Lâm", "Long", "Nam", "Nghĩa", "Phong", "Phúc", "Quân", "Sơn", "Tâm", "Thành", "Thắng", "Thịnh", "Toàn", "Tú", "Tuấn", "Vinh"};
    private static final String[] NAMES_FEMALE = {"Anh", "Bình", "Chi", "Dung", "Hà", "Hằng", "Hoa", "Hương", "Huyền", "Linh", "Mai", "Nhi", "Nhung", "Oanh", "Phương", "Quyên", "Quỳnh", "Thảo", "Trang", "Trinh", "Tuyền", "Uyên", "Vân", "Vy", "Yến"};

    private static final String[] MAJORS = {
            "Công nghệ thông tin", "Khoa học máy tính", "Kỹ thuật phần mềm",
            "An toàn thông tin", "Hệ thống thông tin", "Khoa học dữ liệu",
            "Điện tử viễn thông", "Quản trị kinh doanh", "Ngôn ngữ Anh"
    };

    private static final String[] LOCATIONS = {
            "Thủ Đức, TP.HCM", "Quận 1, TP.HCM", "Bình Thạnh, TP.HCM",
            "Quận 10, TP.HCM", "Gò Vấp, TP.HCM", "Quận 3, TP.HCM", "Tân Bình, TP.HCM"
    };

    private static final String[] INTERESTS = {
            "Coding", "Cà phê", "Guitar", "Gym", "Du lịch",
            "Vẽ tranh", "English", "Đọc sách", "Bóng đá", "Âm nhạc", "Game"
    };

    public static synchronized List<MatchedUser> getMatchedUsers() {
        if (cachedList != null) {
            return cachedList;
        }

        List<MatchedUser> list = new ArrayList<>(250);
        Random rand = new Random(42L); // Seed cố định

        // Đúng 182 Nam, 66 Nữ, 2 Khác = 250 người
        List<String> genders = new ArrayList<>(250);
        for (int i = 0; i < 182; i++) genders.add("Nam");
        for (int i = 0; i < 66; i++) genders.add("Nữ");
        for (int i = 0; i < 2; i++) genders.add("Khác");

        Collections.shuffle(genders, rand);

        long now = System.currentTimeMillis();

        for (int i = 0; i < 250; i++) {
            String id = "match_" + (i + 1);
            String gender = genders.get(i);

            String name;
            String lastName = LAST_NAMES[rand.nextInt(LAST_NAMES.length)];
            if ("Nam".equals(gender)) {
                String middle = MIDDLE_MALE[rand.nextInt(MIDDLE_MALE.length)];
                String firstName = NAMES_MALE[rand.nextInt(NAMES_MALE.length)];
                name = lastName + " " + middle + " " + firstName;
            } else if ("Nữ".equals(gender)) {
                String middle = MIDDLE_FEMALE[rand.nextInt(MIDDLE_FEMALE.length)];
                String firstName = NAMES_FEMALE[rand.nextInt(NAMES_FEMALE.length)];
                name = lastName + " " + middle + " " + firstName;
            } else {
                String middle = rand.nextBoolean() ? MIDDLE_MALE[rand.nextInt(MIDDLE_MALE.length)] : MIDDLE_FEMALE[rand.nextInt(MIDDLE_FEMALE.length)];
                String firstName = rand.nextBoolean() ? NAMES_MALE[rand.nextInt(NAMES_MALE.length)] : NAMES_FEMALE[rand.nextInt(NAMES_FEMALE.length)];
                name = lastName + " " + middle + " " + firstName;
            }

            // Tuổi 18-25, tập trung 19-22
            int age;
            int rAge = rand.nextInt(100);
            if (rAge < 10) age = 18;
            else if (rAge < 30) age = 19;
            else if (rAge < 60) age = 20;
            else if (rAge < 80) age = 21;
            else if (rAge < 92) age = 22;
            else if (rAge < 97) age = 23;
            else if (rAge < 99) age = 24;
            else age = 25;

            // Ngành (ưu tiên 6 ngành IT 75%)
            String major;
            if (rand.nextInt(100) < 75) {
                major = MAJORS[rand.nextInt(6)];
            } else {
                major = MAJORS[6 + rand.nextInt(MAJORS.length - 6)];
            }

            int academicYear = Math.min(4, Math.max(1, age - 18 + 1));
            String location = LOCATIONS[rand.nextInt(LOCATIONS.length)];

            // 2-4 sở thích
            int numInterests = 2 + rand.nextInt(3);
            List<String> userInterests = new ArrayList<>();
            while (userInterests.size() < numInterests) {
                String interest = INTERESTS[rand.nextInt(INTERESTS.length)];
                if (!userInterests.contains(interest)) {
                    userInterests.add(interest);
                }
            }

            int matchCount = 1 + rand.nextInt(5);

            // Tuần 1-12
            int rWeek = rand.nextInt(100);
            int matchWeek;
            if (rWeek < 15) matchWeek = 1 + rand.nextInt(3);
            else if (rWeek < 35) matchWeek = 4 + rand.nextInt(3);
            else if (rWeek < 65) matchWeek = 7 + rand.nextInt(3);
            else matchWeek = 10 + rand.nextInt(3);

            long offsetMillis = (12 - matchWeek) * 7L * 24 * 3600 * 1000 + rand.nextInt(7 * 24 * 3600) * 1000L;
            long matchDateMillis = now - offsetMillis;

            int matchHour = rand.nextInt(24);

            list.add(new MatchedUser(id, name, gender, age, major, academicYear, location,
                    userInterests, matchCount, matchWeek, matchDateMillis, matchHour));
        }

        cachedList = list;
        return cachedList;
    }

    // -------------------------------------------------------- DYNAMIC COMPUTATIONS

    public static int getTotalMatches() {
        return getMatchedUsers().size();
    }

    public static Map<String, Integer> getGenderCounts() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Nam", 0);
        map.put("Nữ", 0);
        map.put("Khác", 0);
        for (MatchedUser u : getMatchedUsers()) {
            map.put(u.getGender(), map.getOrDefault(u.getGender(), 0) + 1);
        }
        return map;
    }

    public static double getAverageAge() {
        List<MatchedUser> users = getMatchedUsers();
        if (users.isEmpty()) return 0;
        int sum = 0;
        for (MatchedUser u : users) {
            sum += u.getAge();
        }
        return (double) sum / users.size();
    }

    public static double getAverageMatchesPerWeek() {
        return (double) getTotalMatches() / 12.0;
    }

    public static Map<Integer, Integer> getAgeDistribution() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int age = 18; age <= 25; age++) {
            map.put(age, 0);
        }
        for (MatchedUser u : getMatchedUsers()) {
            map.put(u.getAge(), map.getOrDefault(u.getAge(), 0) + 1);
        }
        return map;
    }

    public static Map<Integer, Integer> getWeeklyTrend() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int week = 1; week <= 12; week++) {
            map.put(week, 0);
        }
        for (MatchedUser u : getMatchedUsers()) {
            map.put(u.getMatchWeek(), map.getOrDefault(u.getMatchWeek(), 0) + 1);
        }
        return map;
    }

    public static Map<String, Integer> getTopInterests(int topN) {
        Map<String, Integer> counts = new HashMap<>();
        for (MatchedUser u : getMatchedUsers()) {
            for (String interest : u.getInterests()) {
                counts.put(interest, counts.getOrDefault(interest, 0) + 1);
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        Map<String, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(topN, list.size()); i++) {
            result.put(list.get(i).getKey(), list.get(i).getValue());
        }
        return result;
    }

    /** Map<Year (1..4), Map<Gender ("Nam", "Nữ"), Count>> */
    public static Map<Integer, Map<String, Integer>> getAcademicYearByGender() {
        Map<Integer, Map<String, Integer>> map = new LinkedHashMap<>();
        for (int year = 1; year <= 4; year++) {
            Map<String, Integer> gMap = new LinkedHashMap<>();
            gMap.put("Nam", 0);
            gMap.put("Nữ", 0);
            map.put(year, gMap);
        }
        for (MatchedUser u : getMatchedUsers()) {
            if ("Nam".equals(u.getGender()) || "Nữ".equals(u.getGender())) {
                Map<String, Integer> gMap = map.get(u.getAcademicYear());
                if (gMap != null) {
                    gMap.put(u.getGender(), gMap.getOrDefault(u.getGender(), 0) + 1);
                }
            }
        }
        return map;
    }

    public static Map<Integer, Integer> getHourlyDistribution() {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (int hour = 0; hour < 24; hour += 3) {
            map.put(hour, 0);
        }
        for (MatchedUser u : getMatchedUsers()) {
            int slot = (u.getMatchHour() / 3) * 3;
            map.put(slot, map.getOrDefault(slot, 0) + 1);
        }
        return map;
    }

    public static List<String> generateInsights() {
        List<String> list = new ArrayList<>();
        Map<String, Integer> g = getGenderCounts();
        int male = g.getOrDefault("Nam", 0);
        int female = g.getOrDefault("Nữ", 0);
        double malePct = (male * 100.0) / getTotalMatches();
        double ratio = female > 0 ? (double) male / female : male;

        list.add(String.format(java.util.Locale.US, "👨‍🎓 Nam chiếm %.1f%% (%d người), gấp khoảng %.1f lần nữ.", malePct, male, ratio));

        Map<Integer, Integer> ageMap = getAgeDistribution();
        int maxAge = 20;
        int maxCount = 0;
        for (Map.Entry<Integer, Integer> entry : ageMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxAge = entry.getKey();
            }
        }
        list.add(String.format(java.util.Locale.US, "🎂 Độ tuổi Match nhiều nhất là %d tuổi (%d người, chiếm %.1f%%).",
                maxAge, maxCount, (maxCount * 100.0) / getTotalMatches()));

        Map<String, Integer> topInterests = getTopInterests(1);
        if (!topInterests.isEmpty()) {
            Map.Entry<String, Integer> top = topInterests.entrySet().iterator().next();
            list.add(String.format(java.util.Locale.US, "🎸 Sở thích phổ biến nhất: %s với %d lượt chọn.", top.getKey(), top.getValue()));
        }

        list.add("💻 Ngành Công nghệ thông tin và Kỹ thuật phần mềm chiếm tỷ lệ cao nhất trong cộng đồng.");
        return list;
    }
}
