package akram.hassainia.bestposition;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.navigation.NavigationBarView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.jetbrains.annotations.NonNls;

import java.util.ArrayList;

import akram.hassainia.bestposition.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(LayoutInflater.from(MainActivity.this));
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.host, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        binding.bottomNavView.setSelectedItemId(R.id.nav_home);

        if (savedInstanceState==null)
        {
            getSupportFragmentManager().
                    beginTransaction()
                    .replace(R.id.host, new HomeFragment())
                    .commit();
        }

        binding.bottomNavView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {

            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.nav_home)
                {
                    //transaction: affiche home
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.host, new HomeFragment())
                            .commit();
                }

                if (menuItem.getItemId() == R.id.nav_add)
                {
                    //transaction: affiche home
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.host, new AddFragment())
                            .commit();
                }

                if (menuItem.getItemId() == R.id.nav_contacts)
                {
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.host, new ContactsFragment())
                            .commit();
                }

                return true;
            }
        });
    }
}
/*
        binding.btnFetchData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Telechargement t = new Telechargement();
                t.execute();
            }
        });

        binding.btnSendSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String number = binding.edtextnumber.getText().toString();
                SmsManager smsManager =SmsManager.getDefault();
                smsManager.sendTextMessage(number,null,Utilities.REQUEST_SMS,null,null);
            }
        });

        ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                Manifest.permission.SEND_SMS,
                Manifest.permission.READ_SMS,
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.POST_NOTIFICATIONS,
        }, 1);

    }

    public void onRequestPermissionsResult(int requestcode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestcode, permissions, grantResults);
        if (requestcode == 1) {
            if (grantResults.length == 0)
                finish();
            else {
                if (grantResults[0] == PackageManager.PERMISSION_DENIED
                        || grantResults[3] == PackageManager.PERMISSION_DENIED) {
                    finish();
                }
            }
        }
    }


    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    class Telechargement extends AsyncTask {

        ArrayList<Position> data = new ArrayList<>();
        JSONObject result;
        AlertDialog alert;
        @Override
        protected void onPreExecute() {
            AlertDialog.Builder dialog  = new AlertDialog.Builder(MainActivity.this);
            dialog.setTitle("Telechargement");
            dialog.setMessage("Veuillez patintez...");
            alert=dialog.create();
            alert.show();
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            JSONParser parse = new JSONParser();
            result = parse.makeRequest(Utilities.URL_GETALLPOSITION);

            try {
                int success = result.getInt("success");
                if (success==0)
                {
                    String msg = result.getString("message");
                }
                else
                {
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
                throw new RuntimeException(e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            alert.dismiss();
            binding.lvPostion.setAdapter(new ArrayAdapter<>(MainActivity.this,
                    android.R.layout.simple_list_item_1,
                    data));
        }
    }
}
*/
