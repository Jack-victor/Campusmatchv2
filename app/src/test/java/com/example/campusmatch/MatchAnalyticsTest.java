package com.example.campusmatch;

import com.example.campusmatch.data.MatchAnalyticsProvider;
import com.example.campusmatch.data.MatchedUser;

import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Kiểm thử đơn vị (JUnit) cho dữ liệu mô phỏng 250 người đã Match.
 */
public class MatchAnalyticsTest {

    @Test
    public void testExactly250MatchedUsers() {
        List<MatchedUser> users = MatchAnalyticsProvider.getMatchedUsers();
        assertNotNull("Danh sách người dùng Match không được null", users);
        assertEquals("Số người dùng Match phải đúng bằng 250", 250, users.size());
    }

    @Test
    public void testExactGenderDistribution() {
        Map<String, Integer> genderCounts = MatchAnalyticsProvider.getGenderCounts();
        int male = genderCounts.getOrDefault("Nam", 0);
        int female = genderCounts.getOrDefault("Nữ", 0);
        int other = genderCounts.getOrDefault("Khác", 0);

        assertEquals("Số lượng nam phải đúng 182", 182, male);
        assertEquals("Số lượng nữ phải đúng 66", 66, female);
        assertEquals("Số lượng khác phải đúng 2", 2, other);
        assertEquals("Tổng số giới tính phải bằng 250", 250, male + female + other);
    }

    @Test
    public void testAgeDistributionSumIs250() {
        Map<Integer, Integer> ageMap = MatchAnalyticsProvider.getAgeDistribution();
        int total = 0;
        for (int count : ageMap.values()) {
            total += count;
        }
        assertEquals("Tổng số lượng cột phân bố độ tuổi phải đúng 250", 250, total);
    }

    @Test
    public void testWeeklyTrendSumIs250() {
        Map<Integer, Integer> weekMap = MatchAnalyticsProvider.getWeeklyTrend();
        int total = 0;
        for (int count : weekMap.values()) {
            total += count;
        }
        assertEquals("Tổng số lượt Match theo tuần phải đúng 250", 250, total);
    }

    @Test
    public void testDeterministicRepeatableData() {
        List<MatchedUser> list1 = MatchAnalyticsProvider.getMatchedUsers();
        List<MatchedUser> list2 = MatchAnalyticsProvider.getMatchedUsers();

        assertEquals(list1.size(), list2.size());
        for (int i = 0; i < list1.size(); i++) {
            assertEquals("Dữ liệu giữa các lần gọi phải hoàn toàn trùng khớp (cùng seed cố định)",
                    list1.get(i).getName(), list2.get(i).getName());
            assertEquals(list1.get(i).getGender(), list2.get(i).getGender());
            assertEquals(list1.get(i).getAge(), list2.get(i).getAge());
        }
    }
}
