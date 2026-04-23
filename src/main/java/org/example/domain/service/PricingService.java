package org.example.domain.service;

public class PricingService {
    private static final double OFF_PEAK_HOURS = 0.35;
    private static final double PEAK_HOURS = 0.18;
    private static final int START_PEAK_HOURS = 22;
    private static final int END_PEAK_HOURS = 6;

    public static double calculatePrice(int hourOfRequest, int estimationDurationMinutes, int powerOfStationInKW) {
        if(hourOfRequest >= START_PEAK_HOURS || hourOfRequest < END_PEAK_HOURS) {
            return powerOfStationInKW * ((double) estimationDurationMinutes / 60) * PEAK_HOURS;
        }
        return powerOfStationInKW * ((double) estimationDurationMinutes / 60) * OFF_PEAK_HOURS;
    }
}
