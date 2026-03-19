package com.example.xem_thoi_tiet;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherAPI {

    // API lấy thời tiết hiện tại
    @GET("current.json")
    Call<WeatherResponse> getWeather(
            @Query("key") String key,
            @Query("q") String city,
            @Query("aqi") String aqi
    );

    // API lấy dự báo thời tiết
    @GET("forecast.json")
    Call<WeatherResponse> getForecast(
            @Query("key") String key,
            @Query("q") String city,
            @Query("days") int days,
            @Query("aqi") String aqi
    );
}
