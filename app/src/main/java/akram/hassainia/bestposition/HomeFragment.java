package akram.hassainia.bestposition;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import akram.hassainia.bestposition.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;
    boolean isDeleting;
    PositionAdapter adapter;
    ArrayList<Position> masterPositions = new ArrayList<>();
    Set<Integer> favoriteIds = new HashSet<>();
    String searchQuery = "";
    boolean favoritesOnly;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater);

        requestPermissions(new String[]{
                Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.ACCESS_LOCAL_NETWORK,
        }, 1);

        binding.btnSendSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String number = binding.edtextnumber.getText().toString().trim();
                if (number.isEmpty()) {
                    binding.edtextnumber.setError("Phone number is required");
                    return;
                }
                binding.edtextnumber.setError(null);
                if (getContext() == null) {
                    return;
                }
                if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 1);
                    return;
                }
                try {
                    SmsManager smsManager = SmsManager.getDefault();
                    smsManager.sendTextMessage(number, null, Utilities.REQUEST_SMS, null, null);
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Cannot send SMS. Check SMS permission.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.btnFetchData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                refreshPositions();
            }
        });

        loadFavorites();
        adapter = new PositionAdapter(new PositionAdapter.OnPositionActionListener() {
            @Override
            public void onShowOnMap(Position position) {
                showOnMap(position);
            }

            @Override
            public void onEdit(Position position) {
                if (!isDeleting) {
                    openEditor(position);
                }
            }

            @Override
            public void onDelete(Position position) {
                confirmDelete(position);
            }

            @Override
            public void onFavoriteToggle(Position position) {
                toggleFavorite(position);
            }
        });
        binding.rvPositions.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvPositions.setAdapter(adapter);

        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s.toString().trim().toLowerCase();
                applyFilter();
            }
        });

        binding.chipFavoritesOnly.setOnCheckedChangeListener((buttonView, isChecked) -> {
            favoritesOnly = isChecked;
            applyFilter();
        });

        if (getArguments() != null && getArguments().getBoolean("autofetch", false)) {
            refreshPositions();
        }

        return binding.getRoot();

    }

    private void refreshPositions() {
        Telechargement t = new Telechargement();
        t.execute();
    }

    private void showOnMap(Position selected) {
        if (selected == null || getContext() == null) {
            return;
        }
        Intent intent = new Intent(getContext(), MapsActivity.class);
        intent.putExtra("longitude", selected.longitude);
        intent.putExtra("latitude", selected.latitude);
        startActivity(intent);
    }

    private void loadFavorites() {
        favoriteIds = new HashSet<>();
        if (getContext() == null) {
            return;
        }
        SharedPreferences prefs = getContext().getSharedPreferences("favorites", Context.MODE_PRIVATE);
        Set<String> stored = prefs.getStringSet("favorite_ids", new HashSet<String>());
        if (stored != null) {
            for (String value : stored) {
                try {
                    favoriteIds.add(Integer.parseInt(value));
                } catch (NumberFormatException e) {
                    // Ignore corrupted favorite entries.
                }
            }
        }
    }

    private void saveFavorites() {
        if (getContext() == null) {
            return;
        }
        Set<String> stored = new HashSet<>();
        for (Integer id : favoriteIds) {
            stored.add(String.valueOf(id));
        }
        getContext().getSharedPreferences("favorites", Context.MODE_PRIVATE)
                .edit().putStringSet("favorite_ids", stored).apply();
    }

    private void toggleFavorite(Position position) {
        if (favoriteIds.contains(position.idposition)) {
            favoriteIds.remove(position.idposition);
        } else {
            favoriteIds.add(position.idposition);
        }
        saveFavorites();
        applyFilter();
    }

    private void applyFilter() {
        if (adapter == null) {
            return;
        }
        ArrayList<Position> filtered = new ArrayList<>();
        for (Position position : masterPositions) {
            boolean matchesQuery = searchQuery.isEmpty()
                    || (position.pseudo != null && position.pseudo.toLowerCase().contains(searchQuery))
                    || (position.numero != null && position.numero.toLowerCase().contains(searchQuery));
            boolean matchesFavorites = !favoritesOnly || favoriteIds.contains(position.idposition);
            if (matchesQuery && matchesFavorites) {
                filtered.add(position);
            }
        }
        ArrayList<Position> sorted = new ArrayList<>();
        for (Position position : filtered) {
            if (favoriteIds.contains(position.idposition)) {
                sorted.add(position);
            }
        }
        for (Position position : filtered) {
            if (!favoriteIds.contains(position.idposition)) {
                sorted.add(position);
            }
        }
        adapter.setPositions(sorted, favoriteIds);
        if (binding != null) {
            binding.tvEmptyState.setVisibility(sorted.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private void openEditor(Position selected) {
        AddFragment editor = new AddFragment();
        Bundle args = new Bundle();
        args.putInt("idposition", selected.idposition);
        args.putString("pseudo", selected.pseudo);
        args.putString("numero", selected.numero);
        args.putString("longitude", selected.longitude);
        args.putString("latitude", selected.latitude);
        editor.setArguments(args);
        getParentFragmentManager().beginTransaction().replace(R.id.host, editor).commit();
    }

    private void confirmDelete(Position selected) {
        if (isDeleting || getContext() == null) {
            return;
        }
        new AlertDialog.Builder(getContext())
                .setTitle("Delete position?")
                .setMessage(selected.pseudo + " (" + selected.numero + ")")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SuppressionPosition suppression = new SuppressionPosition(selected.idposition);
                    suppression.execute();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void onRequestPermissionsResult(int requestcode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestcode, permissions, grantResults);
        if (requestcode == 1) {
            boolean permissionDenied = grantResults.length == 0;
            for (int i = 0; i < grantResults.length && i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_DENIED
                        && (permissions[i].equals(Manifest.permission.SEND_SMS)
                        || permissions[i].equals(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                    permissionDenied = true;
                    break;
                }
            }
            if (permissionDenied && getActivity() != null) {
                getActivity().finish();
            }
        }
    }

    class Telechargement extends AsyncTask {

        ArrayList<Position> data = new ArrayList<>();
        JSONObject result;
        String errorMessage;
        boolean requestSucceeded;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (binding != null) {
                binding.pbLoading.setVisibility(View.VISIBLE);
                binding.btnFetchData.setEnabled(false);
            }
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            data.clear();
            try {
                JSONParser parse = new JSONParser();
                result = parse.makeRequest(Utilities.URL_GETALLPOSITION);
            } catch (Exception e) {
                result = null;
            }
            if (result == null) {
                errorMessage = "Server unavailable";
                return null;
            }
            try {
                int success = result.getInt("success");
                requestSucceeded = true;
                if (success == 0) {
                    errorMessage = result.optString("message", "No positions found");
                } else {
                    JSONArray tableau = result.getJSONArray("positions");
                    for (int i = 0; i < tableau.length(); i++) {
                        JSONObject ligne = tableau.getJSONObject(i);
                        int idposition = ligne.getInt("idposition");
                        String numero = ligne.getString("numero");
                        String pseudo = ligne.getString("pseudo");
                        String longitude = ligne.getString("longitude");
                        String latitude = ligne.getString("latitude");
                        Position p = new Position(idposition, numero, pseudo, longitude, latitude);
                        data.add(p);
                    }
                }
            } catch (JSONException e) {
                errorMessage = "Invalid server response";
                data.clear();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            if (!isAdded() || getView() == null || binding == null) {
                return;
            }
            binding.pbLoading.setVisibility(View.GONE);
            binding.btnFetchData.setEnabled(true);
            if (requestSucceeded) {
                masterPositions = new ArrayList<>(data);
                applyFilter();
            }
            if (errorMessage != null) {
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        }
    }

    class SuppressionPosition extends AsyncTask {

        int success;
        String errorMessage;
        final int idposition;

        SuppressionPosition(int idposition) {
            this.idposition = idposition;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            isDeleting = true;
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            HashMap<String, String> params = new HashMap<>();
            params.put("idposition", String.valueOf(idposition));

            JSONObject result = null;
            try {
                JSONParser parser = new JSONParser();
                result = parser.makeHttpRequest(Utilities.URL_DELETEPOSITION, "POST", params);
            } catch (Exception e) {
                result = null;
            }
            if (result == null) {
                errorMessage = "Server unavailable or invalid response";
                return null;
            }
            success = result.optInt("success", 0);
            if (success != 1) {
                errorMessage = result.optString("message", "Failed to delete position");
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            isDeleting = false;
            if (!isAdded() || getView() == null || binding == null) {
                return;
            }
            if (success == 1) {
                Toast.makeText(getContext(), "Position deleted", Toast.LENGTH_SHORT).show();
                refreshPositions();
            } else {
                Toast.makeText(getContext(),
                        errorMessage != null ? errorMessage : "Failed to delete position",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

}