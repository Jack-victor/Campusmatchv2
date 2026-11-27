package com.example.campusmatch.fragments;

import androidx.lifecycle.ViewModel;

/**
 * Giữ trạng thái bộ lọc của tab Khám phá theo vòng đời của MainActivity,
 * nên đổi tab hoặc xoay màn hình không làm mất bộ lọc đã chọn.
 */
public class DiscoveryFilterState extends ViewModel {
    public static final String ALL = "Tất cả";

    public String interest = ALL;
    public String location = ALL;
    public String ageRange = ALL;
    public boolean sortByClosest = false;

    public void reset() {
        interest = ALL;
        location = ALL;
        ageRange = ALL;
        sortByClosest = false;
    }
}
