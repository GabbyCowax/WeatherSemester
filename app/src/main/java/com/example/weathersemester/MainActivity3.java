package com.example.weathersemester;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity3 extends AppCompatActivity {

    private EditText cityInput;
    private Button getWeatherButton;
    private TextView locationText, tempText, conditionText, hlText;
    private TextView resultCity, resultTemp, resultCondition;
    private TextView visibilityText, humidityText, pressureValText;
    private TextView mapTempText, homeLocationName;

    private final String apiKey = "babab05f2e0abe404019d6b968cd0a8c";
    private final OkHttpClient client = new OkHttpClient();
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main3);

        // Initialize Location Services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize UI Elements
        cityInput = findViewById(R.id.city_input);
        getWeatherButton = findViewById(R.id.get_weather_button);
        
        locationText = findViewById(R.id.location_text);
        tempText = findViewById(R.id.temp_text);
        conditionText = findViewById(R.id.condition_text);
        hlText = findViewById(R.id.h_l_text);

        resultCity = findViewById(R.id.result_city);
        resultTemp = findViewById(R.id.result_temp);
        resultCondition = findViewById(R.id.result_condition);

        visibilityText = findViewById(R.id.visibility_text);
        humidityText = findViewById(R.id.humidity_text);
        pressureValText = findViewById(R.id.pressure_val_text);
        
        mapTempText = findViewById(R.id.map_temp_text);
        homeLocationName = findViewById(R.id.home_location_name);

        // Handle Status Bar Insets for the Sticky Header
        View stickyHeader = findViewById(R.id.sticky_header);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            stickyHeader.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        // Start GIF animation if background is a GIF
        startLiveWallpaper();

        // Get Current Location Weather on Start
        getCurrentLocationWeather();

        getWeatherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = cityInput.getText().toString().trim();
                if (!city.isEmpty()) {
                    fetchWeatherDataByCity(city);
                } else {
                    Toast.makeText(MainActivity3.this, "Please enter a city",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void getCurrentLocationWeather() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED 
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            fetchWeatherDataByCoords(location.getLatitude(), location.getLongitude());
                        } else {
                            // Fallback if location is null (e.g. GPS off)
                            fetchWeatherDataByCity("London");
                        }
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocationWeather();
            } else {
                Toast.makeText(this, "Permission denied. Showing default weather.", Toast.LENGTH_SHORT).show();
                fetchWeatherDataByCity("London");
            }
        }
    }

    private void startLiveWallpaper() {
        Drawable background = findViewById(R.id.main).getBackground();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && background instanceof AnimatedImageDrawable) {
            ((AnimatedImageDrawable) background).start();
        }
    }

    private void fetchWeatherDataByCity(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&units=imperial&appid=" + apiKey;
        makeApiCall(url);
    }

    private void fetchWeatherDataByCoords(double lat, double lon) {
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" 
                + lat + "&lon=" + lon + "&units=imperial&appid=" + apiKey;
        makeApiCall(url);
    }

    private void makeApiCall(String url) {
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity3.this, "Network Error",
                        Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    try {
                        JSONObject jsonBody = new JSONObject(responseData);
                        updateUI(jsonBody);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity3.this, "Location not found",
                            Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private void updateUI(JSONObject json) throws JSONException {
        // Parse Main Data
        JSONObject main = json.getJSONObject("main");
        double temp = main.getDouble("temp");
        double tempMin = main.getDouble("temp_min");
        double tempMax = main.getDouble("temp_max");
        int humidity = main.getInt("humidity");
        double pressure = main.getDouble("pressure");

        // Parse Weather Array
        JSONObject weather = json.getJSONArray("weather").getJSONObject(0);
        String description = weather.getString("description");
        String cityName = json.getString("name");

        // Visibility
        int visibility = json.optInt("visibility", 10000) / 1609; // Convert meters to miles approx

        runOnUiThread(() -> {
            // Update Sticky Header
            locationText.setText(cityName);
            tempText.setText(Math.round(temp) + "°");
            conditionText.setText(capitalize(description));
            hlText.setText("H:" + Math.round(tempMax) + "°  L:" + Math.round(tempMin) + "°");

            // Update Result Card
            resultCity.setText("City: " + cityName);
            resultTemp.setText("Temperature: " + Math.round(temp) + "°F");
            resultCondition.setText("Condition: " + capitalize(description));

            // Update Side-by-side cards
            visibilityText.setText(visibility + " mi");
            humidityText.setText(humidity + "%");
            pressureValText.setText(String.valueOf(pressure));

            // Update Map Temp bubble
            mapTempText.setText(String.valueOf(Math.round(temp)));
            
            // Update Details Card
            homeLocationName.setText(cityName);

            // Clear input
            cityInput.setText("");
        });
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
