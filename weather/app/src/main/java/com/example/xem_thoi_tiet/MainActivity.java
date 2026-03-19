package com.example.xem_thoi_tiet;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private final String apiKey = "881c3c21cac144d69fd62744261201";

    EditText edtCity;
    Button btnGetWeather;
    TextView txtTemp, txtStatus, txtCity, txtForecast;
    LottieAnimationView iconWeather;
    BarChart barChart;

    WeatherAPI api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtCity = findViewById(R.id.edtCity);
        btnGetWeather = findViewById(R.id.btnGetWeather);
        txtTemp = findViewById(R.id.txtTemp);
        txtStatus = findViewById(R.id.txtStatus);
        txtCity = findViewById(R.id.txtCity);
        txtForecast = findViewById(R.id.txtForecast);
        iconWeather = findViewById(R.id.iconWeather);
        barChart = findViewById(R.id.barChart);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.weatherapi.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(WeatherAPI.class);

        btnGetWeather.setOnClickListener(v -> loadWeather());
    }

    private void loadWeather() {
        String city = edtCity.getText().toString().trim();

        if (city.isEmpty()) {
            txtStatus.setText("Hãy nhập tên thành phố!");
            return;
        }

        // ---- GỌI FORECAST 3 NGÀY ----
        Call<WeatherResponse> call =
                api.getForecast(apiKey, city, 3, "no");

        call.enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call,
                                   Response<WeatherResponse> response) {

                if (!response.isSuccessful()) {
                    txtStatus.setText("Không tìm thấy thành phố!");
                    return;
                }

                WeatherResponse d = response.body();
                if (d == null || d.location == null || d.current == null) {
                    txtStatus.setText("Dữ liệu không hợp lệ!");
                    return;
                }

                // THỜI TIẾT HIỆN TẠI
                txtCity.setText(d.location.name + ", " + d.location.country);
                txtTemp.setText(d.current.temp_c + "°C");
                txtStatus.setText(d.current.condition.text);
                setWeatherAnimation(d.current.condition.text);

                // DỰ BÁO 3 NGÀY
                showForecastText(d);
                showForecastChart(d);
            }

            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                txtStatus.setText("Lỗi kết nối mạng!");
            }
        });
    }

    private void setWeatherAnimation(String status) {
        if (status == null) return;

        String s = status.toLowerCase();
        if (s.contains("sun") || s.contains("clear")) {
            iconWeather.setAnimation(R.raw.sunny);
        } else if (s.contains("cloud")) {
            iconWeather.setAnimation(R.raw.cloudy);
        } else if (s.contains("rain")) {
            iconWeather.setAnimation(R.raw.rain);
        } else if (s.contains("storm") || s.contains("thunder")) {
            iconWeather.setAnimation(R.raw.storm);
        } else {
            iconWeather.setAnimation(R.raw.sunny);
        }

        iconWeather.playAnimation();
    }

    private void showForecastText(WeatherResponse data) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 3; i++) {
            sb.append("Ngày: ").append(data.forecast.forecastday.get(i).date)
                    .append("\nNhiệt độ cao nhất: ")
                    .append(data.forecast.forecastday.get(i).day.maxtemp_c)
                    .append("°C\nNhiệt độ thấp nhất: ")
                    .append(data.forecast.forecastday.get(i).day.mintemp_c)
                    .append("°C\n\n");
        }

        txtForecast.setText(sb.toString());
    }

    private void showForecastChart(WeatherResponse data) {

        float d1 = (float) data.forecast.forecastday.get(0).day.maxtemp_c;
        float d2 = (float) data.forecast.forecastday.get(1).day.maxtemp_c;
        float d3 = (float) data.forecast.forecastday.get(2).day.maxtemp_c;

        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(1, d1));
        entries.add(new BarEntry(2, d2));
        entries.add(new BarEntry(3, d3));

        BarDataSet dataSet = new BarDataSet(entries, "Nhiệt độ 3 ngày (°C)");
        dataSet.setValueTextSize(14f);
        dataSet.setColors(
                Color.rgb(255, 193, 7),
                Color.rgb(33, 150, 243),
                Color.rgb(76, 175, 80)
        );
        dataSet.setValueTextColor(Color.WHITE);

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);
        barChart.animateY(1200);
        barChart.getDescription().setEnabled(false);

        String[] labels = {"", "Ngày 1", "Ngày 2", "Ngày 3"};
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setGranularity(1f);

        barChart.getAxisLeft().setTextColor(Color.WHITE);
        barChart.getAxisRight().setTextColor(Color.WHITE);

        barChart.invalidate();
    }
}
