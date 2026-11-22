package com.example.campusmatch.fragments;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.example.campusmatch.MatchedUsersActivity;
import com.example.campusmatch.R;
import com.example.campusmatch.data.MatchAnalyticsProvider;
import com.example.campusmatch.data.MatchedUser;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment hiển thị màn hình Thống kê cộng đồng với 250 người đã Match và các biểu đồ tương tác MPAndroidChart.
 */
public class StatsFragment extends Fragment {

    private TextView tvKpiTotalMatches, tvKpiMalePct, tvKpiFemalePct, tvKpiAvgAge, tvKpiAvgWeekly;
    private PieChart chartGender;
    private BarChart chartAge, chartAcademicYear, chartHourly;
    private LineChart chartWeekly;
    private HorizontalBarChart chartInterests;
    private LinearLayout layoutInsightsContainer;
    private Button btnViewMatchedUsers;
    private NestedScrollView scrollViewStats;
    private ObjectAnimator autoScrollAnimator;

    // Màu thương hiệu: Nam = brand_blue (#2196F3), Nữ = brand_pink (#FF4081), Khác = brand_purple (#7F3DFF)
    private static final int COLOR_BLUE = Color.parseColor("#2196F3");
    private static final int COLOR_PINK = Color.parseColor("#FF4081");
    private static final int COLOR_PURPLE = Color.parseColor("#7F3DFF");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        scrollViewStats = view.findViewById(R.id.scrollViewStats);
        if (scrollViewStats != null) {
            scrollViewStats.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                    stopAutoScroll();
                }
                return false;
            });
        }

        tvKpiTotalMatches = view.findViewById(R.id.tvKpiTotalMatches);
        tvKpiMalePct = view.findViewById(R.id.tvKpiMalePct);
        tvKpiFemalePct = view.findViewById(R.id.tvKpiFemalePct);
        tvKpiAvgAge = view.findViewById(R.id.tvKpiAvgAge);
        tvKpiAvgWeekly = view.findViewById(R.id.tvKpiAvgWeekly);

        chartGender = view.findViewById(R.id.chartGender);
        chartAge = view.findViewById(R.id.chartAge);
        chartWeekly = view.findViewById(R.id.chartWeekly);
        chartInterests = view.findViewById(R.id.chartInterests);
        chartAcademicYear = view.findViewById(R.id.chartAcademicYear);
        chartHourly = view.findViewById(R.id.chartHourly);

        layoutInsightsContainer = view.findViewById(R.id.layoutInsightsContainer);
        btnViewMatchedUsers = view.findViewById(R.id.btnViewMatchedUsers);

        btnViewMatchedUsers.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MatchedUsersActivity.class);
            startActivity(intent);
        });

        View btnStartExperience = view.findViewById(R.id.btnStartExperience);
        if (btnStartExperience != null) {
            btnStartExperience.setOnClickListener(v -> {
                if (getActivity() instanceof com.example.campusmatch.MainActivity) {
                    ((com.example.campusmatch.MainActivity) getActivity()).navigateToDiscoveryTab();
                }
            });
        }

        setupKpiCards();
        setupGenderDonutChart();
        setupAgeBarChart();
        setupWeeklyLineChart();
        setupInterestsBarChart();
        setupAcademicYearGroupedBarChart();
        setupHourlyBarChart();
        setupInsights();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        startAutoScroll();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopAutoScroll();
    }

    private void startAutoScroll() {
        if (scrollViewStats == null) return;

        scrollViewStats.post(() -> {
            if (!isAdded() || scrollViewStats == null) return;
            View child = scrollViewStats.getChildAt(0);
            if (child == null) return;

            int maxScroll = child.getHeight() - scrollViewStats.getHeight();
            if (maxScroll <= 0) return;

            stopAutoScroll();

            autoScrollAnimator = ObjectAnimator.ofInt(scrollViewStats, "scrollY", 0, maxScroll);
            autoScrollAnimator.setDuration(7000); // Tự động cuộn mượt xuống đáy trang trong 7 giây
            autoScrollAnimator.setStartDelay(1200); // Chờ 1.2s cho hiệu ứng đếm số KPI hoàn thành
            autoScrollAnimator.setInterpolator(new LinearInterpolator());
            autoScrollAnimator.start();
        });
    }

    private void stopAutoScroll() {
        if (autoScrollAnimator != null && autoScrollAnimator.isRunning()) {
            autoScrollAnimator.cancel();
            autoScrollAnimator = null;
        }
    }

    private void setupKpiCards() {
        int total = MatchAnalyticsProvider.getTotalMatches();

        // Hiệu ứng đếm số chạy lên từ 0 đến 250
        ValueAnimator animator = ValueAnimator.ofInt(0, total);
        animator.setDuration(1200);
        animator.addUpdateListener(animation -> {
            if (tvKpiTotalMatches != null) {
                tvKpiTotalMatches.setText(String.valueOf(animation.getAnimatedValue()));
            }
        });
        animator.start();

        Map<String, Integer> g = MatchAnalyticsProvider.getGenderCounts();
        int male = g.getOrDefault("Nam", 0);
        int female = g.getOrDefault("Nữ", 0);
        double malePct = (male * 100.0) / total;
        double femalePct = (female * 100.0) / total;

        tvKpiMalePct.setText(String.format(Locale.US, "%.1f%%", malePct));
        tvKpiFemalePct.setText(String.format(Locale.US, "%.1f%%", femalePct));
        tvKpiAvgAge.setText(String.format(Locale.US, "%.1f", MatchAnalyticsProvider.getAverageAge()));
        tvKpiAvgWeekly.setText(String.format(Locale.US, "%.1f", MatchAnalyticsProvider.getAverageMatchesPerWeek()));
    }

    private void setupGenderDonutChart() {
        if (chartGender == null) return;

        Map<String, Integer> g = MatchAnalyticsProvider.getGenderCounts();
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(g.getOrDefault("Nam", 0), "Nam"));
        entries.add(new PieEntry(g.getOrDefault("Nữ", 0), "Nữ"));
        entries.add(new PieEntry(g.getOrDefault("Khác", 0), "Khác"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(COLOR_BLUE, COLOR_PINK, COLOR_PURPLE);
        dataSet.setSliceSpace(3f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(13f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.US, "%.0f", value);
            }
        });

        chartGender.setData(data);
        chartGender.setDrawHoleEnabled(true);
        chartGender.setHoleColor(Color.WHITE);
        chartGender.setHoleRadius(52f);
        chartGender.setTransparentCircleRadius(57f);
        chartGender.setCenterText("250\nMatches");
        chartGender.setCenterTextSize(16f);
        chartGender.setCenterTextColor(COLOR_PURPLE);
        chartGender.getDescription().setEnabled(false);
        chartGender.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        chartGender.animateY(1000);
        chartGender.invalidate();
    }

    private void setupAgeBarChart() {
        if (chartAge == null) return;

        Map<Integer, Integer> map = MatchAnalyticsProvider.getAgeDistribution();
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        int idx = 0;
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            entries.add(new BarEntry(idx, e.getValue()));
            labels.add(e.getKey() + "t");
            idx++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Số người");
        dataSet.setColor(COLOR_PURPLE);
        dataSet.setValueTextColor(COLOR_PURPLE);
        dataSet.setValueTextSize(11f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.55f);

        chartAge.setData(data);
        chartAge.getDescription().setEnabled(false);
        chartAge.getLegend().setEnabled(false);

        XAxis xAxis = chartAge.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        chartAge.getAxisRight().setEnabled(false);
        chartAge.animateY(1000);
        chartAge.invalidate();
    }

    private void setupWeeklyLineChart() {
        if (chartWeekly == null) return;

        Map<Integer, Integer> map = MatchAnalyticsProvider.getWeeklyTrend();
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            entries.add(new Entry(e.getKey() - 1, e.getValue()));
            labels.add("T" + e.getKey());
        }

        LineDataSet dataSet = new LineDataSet(entries, "Lượt Match");
        dataSet.setColor(COLOR_PURPLE);
        dataSet.setCircleColor(COLOR_PURPLE);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData data = new LineData(dataSet);
        chartWeekly.setData(data);
        chartWeekly.getDescription().setEnabled(false);
        chartWeekly.getLegend().setEnabled(false);

        XAxis xAxis = chartWeekly.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);

        chartWeekly.getAxisRight().setEnabled(false);
        chartWeekly.animateX(1000);
        chartWeekly.invalidate();
    }

    private void setupInterestsBarChart() {
        if (chartInterests == null) return;

        Map<String, Integer> map = MatchAnalyticsProvider.getTopInterests(8);
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        // MPAndroidChart HorizontalBarChart xếp từ dưới lên nên đảo ngược danh sách
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        for (int i = list.size() - 1; i >= 0; i--) {
            int idx = list.size() - 1 - i;
            entries.add(new BarEntry(idx, list.get(i).getValue()));
            labels.add(list.get(i).getKey());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Lượt chọn");
        dataSet.setColor(COLOR_PINK);
        dataSet.setValueTextSize(11f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        chartInterests.setData(data);
        chartInterests.getDescription().setEnabled(false);
        chartInterests.getLegend().setEnabled(false);

        XAxis xAxis = chartInterests.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        chartInterests.getAxisRight().setEnabled(false);
        chartInterests.animateY(1000);
        chartInterests.invalidate();
    }

    private void setupAcademicYearGroupedBarChart() {
        if (chartAcademicYear == null) return;

        Map<Integer, Map<String, Integer>> map = MatchAnalyticsProvider.getAcademicYearByGender();
        List<BarEntry> maleEntries = new ArrayList<>();
        List<BarEntry> femaleEntries = new ArrayList<>();

        for (int year = 1; year <= 4; year++) {
            Map<String, Integer> gMap = map.get(year);
            int male = gMap != null ? gMap.getOrDefault("Nam", 0) : 0;
            int female = gMap != null ? gMap.getOrDefault("Nữ", 0) : 0;
            maleEntries.add(new BarEntry(year - 1, male));
            femaleEntries.add(new BarEntry(year - 1, female));
        }

        BarDataSet set1 = new BarDataSet(maleEntries, "Nam");
        set1.setColor(COLOR_BLUE);
        BarDataSet set2 = new BarDataSet(femaleEntries, "Nữ");
        set2.setColor(COLOR_PINK);

        float groupSpace = 0.2f;
        float barSpace = 0.05f;
        float barWidth = 0.35f;

        BarData data = new BarData(set1, set2);
        data.setBarWidth(barWidth);

        chartAcademicYear.setData(data);
        chartAcademicYear.getDescription().setEnabled(false);

        XAxis xAxis = chartAcademicYear.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Năm 1", "Năm 2", "Năm 3", "Năm 4"}));
        xAxis.setGranularity(1f);
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(4f);
        xAxis.setCenterAxisLabels(true);

        chartAcademicYear.groupBars(0f, groupSpace, barSpace);
        chartAcademicYear.getAxisRight().setEnabled(false);
        chartAcademicYear.animateY(1000);
        chartAcademicYear.invalidate();
    }

    private void setupHourlyBarChart() {
        if (chartHourly == null) return;

        Map<Integer, Integer> map = MatchAnalyticsProvider.getHourlyDistribution();
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        int idx = 0;
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            entries.add(new BarEntry(idx, e.getValue()));
            labels.add(e.getKey() + "h-" + (e.getKey() + 3) + "h");
            idx++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Lượt Match");
        dataSet.setColor(COLOR_BLUE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.55f);

        chartHourly.setData(data);
        chartHourly.getDescription().setEnabled(false);
        chartHourly.getLegend().setEnabled(false);

        XAxis xAxis = chartHourly.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);

        chartHourly.getAxisRight().setEnabled(false);
        chartHourly.animateY(1000);
        chartHourly.invalidate();
    }

    private void setupInsights() {
        if (layoutInsightsContainer == null) return;
        layoutInsightsContainer.removeAllViews();

        List<String> insights = MatchAnalyticsProvider.generateInsights();
        for (String text : insights) {
            TextView tv = new TextView(requireContext());
            tv.setText(text);
            tv.setTextSize(13.5f);
            tv.setTextColor(Color.parseColor("#374151"));
            tv.setPadding(0, 6, 0, 6);
            layoutInsightsContainer.addView(tv);
        }
    }

    private float sp() { return 13f; }
}
