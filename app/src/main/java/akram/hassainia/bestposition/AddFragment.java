package akram.hassainia.bestposition;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONObject;

import java.util.HashMap;

import akram.hassainia.bestposition.databinding.FragmentAddBinding;

public class AddFragment extends Fragment {

    FragmentAddBinding binding;
    boolean isSaving;
    boolean isEditing;
    int editingId = -1;

    private final ActivityResultLauncher<Intent> mapSelectionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && binding != null) {
                    String latitude = result.getData().getStringExtra("latitude");
                    String longitude = result.getData().getStringExtra("longitude");
                    if (latitude != null && longitude != null) {
                        binding.edLatitude.setText(latitude);
                        binding.edLongitude.setText(longitude);
                        binding.edLatitude.setError(null);
                        binding.edLongitude.setError(null);
                    }
                }
                // RESULT_CANCELED (back pressed): leave the fields untouched.
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAddBinding.inflate(inflater);

        if (getArguments() != null && getArguments().containsKey("idposition")) {
            editingId = getArguments().getInt("idposition", -1);
            if (editingId > 0) {
                isEditing = true;
                binding.tvTitle.setText("Edit Position");
                binding.btnsave.setText("Update");
                if (getArguments().getString("pseudo") != null) {
                    binding.edtextpseudo.setText(getArguments().getString("pseudo"));
                }
                if (getArguments().getString("numero") != null) {
                    binding.edtextnumero.setText(getArguments().getString("numero"));
                }
                if (getArguments().getString("longitude") != null) {
                    binding.edLongitude.setText(getArguments().getString("longitude"));
                }
                if (getArguments().getString("latitude") != null) {
                    binding.edLatitude.setText(getArguments().getString("latitude"));
                }
            }
        }

        binding.btnsave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                savePosition();
            }
        });

        binding.btnCurrentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                retrieveCurrentLocation();
            }
        });

        binding.btnmap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (getContext() == null) {
                    return;
                }
                Intent intent = new Intent(getContext(), MapsActivity.class);
                intent.putExtra("mode", "select");
                String longitude = binding.edLongitude.getText().toString().trim();
                String latitude = binding.edLatitude.getText().toString().trim();
                if (!longitude.isEmpty() && !latitude.isEmpty()) {
                    try {
                        double longitudeValue = Double.parseDouble(longitude);
                        double latitudeValue = Double.parseDouble(latitude);
                        if (latitudeValue >= -90 && latitudeValue <= 90
                                && longitudeValue >= -180 && longitudeValue <= 180) {
                            intent.putExtra("longitude", longitude);
                            intent.putExtra("latitude", latitude);
                        }
                    } catch (NumberFormatException e) {
                        // Invalid current fields: open the map without a starting marker.
                    }
                }
                mapSelectionLauncher.launch(intent);
            }
        });

        return binding.getRoot();
    }

    private void savePosition() {
        if (isSaving) {
            return;
        }
        String pseudo = binding.edtextpseudo.getText().toString().trim();
        String numero = binding.edtextnumero.getText().toString().trim();
        String longitude = binding.edLongitude.getText().toString().trim();
        String latitude = binding.edLatitude.getText().toString().trim();

        boolean valid = true;
        binding.edtextpseudo.setError(null);
        binding.edtextnumero.setError(null);
        binding.edLongitude.setError(null);
        binding.edLatitude.setError(null);

        if (pseudo.isEmpty()) {
            binding.edtextpseudo.setError("Pseudo is required");
            valid = false;
        }
        if (numero.isEmpty()) {
            binding.edtextnumero.setError("Numero is required");
            valid = false;
        }
        Double longitudeValue = parseCoordinate(longitude, binding.edLongitude,
                "Longitude is required", "Invalid longitude");
        if (longitudeValue == null) {
            valid = false;
        } else if (longitudeValue < -180 || longitudeValue > 180) {
            binding.edLongitude.setError("Longitude must be between -180 and 180");
            valid = false;
        }
        Double latitudeValue = parseCoordinate(latitude, binding.edLatitude,
                "Latitude is required", "Invalid latitude");
        if (latitudeValue == null) {
            valid = false;
        } else if (latitudeValue < -90 || latitudeValue > 90) {
            binding.edLatitude.setError("Latitude must be between -90 and 90");
            valid = false;
        }
        if (!valid) {
            return;
        }

        AjoutPosition ajout = new AjoutPosition(isEditing ? editingId : -1, pseudo, numero, longitude, latitude);
        ajout.execute();
    }

    private void goToHomeWithRefresh() {
        HomeFragment home = new HomeFragment();
        Bundle args = new Bundle();
        args.putBoolean("autofetch", true);
        home.setArguments(args);
        getParentFragmentManager().beginTransaction().replace(R.id.host, home).commit();
    }

    private Double parseCoordinate(String value, android.widget.EditText field,
                                   String emptyMessage, String invalidMessage) {
        if (value.isEmpty()) {
            field.setError(emptyMessage);
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            field.setError(invalidMessage);
            return null;
        }
    }

    private void retrieveCurrentLocation() {
        Context context = getContext();
        if (context == null || binding == null) {
            return;
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
            }, 2);
            return;
        }
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager != null && !locationManager.isLocationEnabled()) {
            Toast.makeText(context, "Location is disabled. Please enable GPS.", Toast.LENGTH_SHORT).show();
            return;
        }
        binding.btnCurrentLocation.setEnabled(false);
        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(context);
        try {
            client.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                @Override
                public void onComplete(@NonNull Task<Location> task) {
                    if (binding != null) {
                        binding.btnCurrentLocation.setEnabled(true);
                    }
                    Location location = task.isSuccessful() ? task.getResult() : null;
                    if (location != null && isAdded() && binding != null) {
                        binding.edLatitude.setText(String.valueOf(location.getLatitude()));
                        binding.edLongitude.setText(String.valueOf(location.getLongitude()));
                    } else if (isAdded() && getContext() != null) {
                        Toast.makeText(getContext(), "Current location unavailable", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (SecurityException e) {
            if (binding != null) {
                binding.btnCurrentLocation.setEnabled(true);
            }
            if (getContext() != null) {
                Toast.makeText(getContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 2) {
            boolean granted = false;
            for (int i = 0; i < grantResults.length && i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED
                        && (permissions[i].equals(Manifest.permission.ACCESS_FINE_LOCATION)
                        || permissions[i].equals(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                    granted = true;
                    break;
                }
            }
            if (granted) {
                retrieveCurrentLocation();
            } else if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Location permission denied. Cannot retrieve current GPS position.", Toast.LENGTH_SHORT).show();
            }
        }
    }
    class AjoutPosition extends AsyncTask {

        int success;
        String errorMessage;
        final int idposition;
        final String pseudo;
        final String numero;
        final String longitude;
        final String latitude;

        AjoutPosition(int idposition, String pseudo, String numero, String longitude, String latitude) {
            this.idposition = idposition;
            this.pseudo = pseudo;
            this.numero = numero;
            this.longitude = longitude;
            this.latitude = latitude;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            isSaving = true;
            if (binding != null) {
                binding.btnsave.setEnabled(false);
            }
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            boolean editing = idposition > 0;
            HashMap<String, String> params = new HashMap<>();
            if (editing) {
                params.put("idposition", String.valueOf(idposition));
            }
            params.put("pseudo", pseudo);
            params.put("numero", numero);
            params.put("longitude", longitude);
            params.put("latitude", latitude);

            JSONObject result = null;
            try {
                JSONParser parser = new JSONParser();
                result = parser.makeHttpRequest(
                        editing ? Utilities.URL_UPDATEPOSITION : Utilities.URL_ADDPOSITION,
                        editing ? "POST" : "GET", params);
            } catch (Exception e) {
                result = null;
            }
            if (result == null) {
                errorMessage = "Server unavailable or invalid response";
                return null;
            }
            success = result.optInt("success", 0);
            if (success != 1) {
                errorMessage = result.optString("message",
                        editing ? "Failed to update position" : "Failed to save position");
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            isSaving = false;
            if (!isAdded() || getView() == null || binding == null) {
                return;
            }
            binding.btnsave.setEnabled(true);
            if (success == 1) {
                Toast.makeText(getContext(),
                        idposition > 0 ? "Position updated" : "Position saved",
                        Toast.LENGTH_SHORT).show();
                if (idposition > 0) {
                    goToHomeWithRefresh();
                }
            } else {
                Toast.makeText(getContext(),
                        errorMessage != null ? errorMessage
                                : (idposition > 0 ? "Failed to update position" : "Failed to save position"),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}