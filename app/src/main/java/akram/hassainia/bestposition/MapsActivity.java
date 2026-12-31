package akram.hassainia.bestposition;

import androidx.fragment.app.FragmentActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.zip.Inflater;

import akram.hassainia.bestposition.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;

    double longtitude,latitude;
    boolean selectMode;
    boolean hasPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        selectMode = "select".equals(this.getIntent().getStringExtra("mode"));
        hasPosition = false;
        String longitudeExtra = this.getIntent().getStringExtra("longitude");
        String latitudeExtra = this.getIntent().getStringExtra("latitude");
        if (longitudeExtra != null && latitudeExtra != null) {
            try {
                longtitude = Double.parseDouble(longitudeExtra);
                latitude = Double.parseDouble(latitudeExtra);
                hasPosition = latitude >= -90 && latitude <= 90
                        && longtitude >= -180 && longtitude <= 180;
            } catch (NumberFormatException e) {
                hasPosition = false;
            }
        }
    }
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        if (hasPosition) {
            LatLng position = new LatLng(latitude, longtitude);
            mMap.addMarker(new MarkerOptions().position(position)
                    .title(selectMode ? "Tap a location to select it" : "Your Friend is here, tap to add"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15));
        } else if (!selectMode) {
            Toast.makeText(this, "Invalid location", Toast.LENGTH_SHORT).show();
            finish();
            return;
        } else {
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(0, 0), 2));
        }

        if (selectMode) {
            mMap.setOnMapClickListener(latLng -> {
                Intent result = new Intent();
                result.putExtra("latitude", String.valueOf(latLng.latitude));
                result.putExtra("longitude", String.valueOf(latLng.longitude));
                setResult(RESULT_OK, result);
                finish();
            });
        }
    }
}
