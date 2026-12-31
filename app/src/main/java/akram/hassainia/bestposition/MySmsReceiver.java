package akram.hassainia.bestposition;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.pm.PackageManager;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

public class MySmsReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String messageBody, phoneNumber;
        if (intent != null && "android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null && pdus.length > 0) {
                    final SmsMessage[] messages = new SmsMessage[pdus.length];
                    for (int i = 0; i < pdus.length; i++) {
                        messages[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
                    }
                    if (messages.length > 0) {
                        StringBuilder bodyBuilder = new StringBuilder();
                        for (SmsMessage message : messages) {
                            if (message.getMessageBody() != null) {
                                bodyBuilder.append(message.getMessageBody());
                            }
                        }
                        messageBody = bodyBuilder.toString();
                        phoneNumber = messages[0].getDisplayOriginatingAddress();
                        Toast.makeText(context,
                                        "Message : " + messageBody + "Reçu de la part de;" + phoneNumber,
                                        Toast.LENGTH_LONG)
                                .show();


                        if (messageBody != null && messageBody.contains(Utilities.REQUEST_SMS)) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                                    && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                Toast.makeText(context, "Location permission not granted", Toast.LENGTH_SHORT).show();
                            } else {
                                final PendingResult pendingResult = goAsync();
                                FusedLocationProviderClient mclient = LocationServices.getFusedLocationProviderClient(context);
                                mclient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Location> task) {
                                        try {
                                            Location maposition = task.isSuccessful() ? task.getResult() : null;
                                            if (maposition != null) {
                                                double longitude = maposition.getLongitude();
                                                double latitude = maposition.getLatitude();

                                                try {
                                                    SmsManager manager = SmsManager.getDefault();
                                                    manager.sendTextMessage(
                                                            phoneNumber,
                                                            null,
                                                            Utilities.RESPONSE_SMS + "#" + longitude + "#" + latitude,
                                                            null,
                                                            null
                                                    );
                                                } catch (Exception e) {
                                                    Toast.makeText(context, "Cannot send SMS response", Toast.LENGTH_SHORT).show();
                                                }
                                            } else {
                                                Toast.makeText(context, "pas de position detecté", Toast.LENGTH_SHORT).show();
                                            }
                                        } finally {
                                            pendingResult.finish();
                                        }
                                    }
                                });
                            }
                        }
                        if(messageBody != null && messageBody.startsWith(Utilities.RESPONSE_SMS))
                        {
                            String[] parts = messageBody.split("#");
                            if (parts.length >= 3) {
                                String longitude = parts[1];
                                String latitude = parts[2];
                                boolean validCoordinates = false;
                                try {
                                    double longitudeValue = Double.parseDouble(longitude);
                                    double latitudeValue = Double.parseDouble(latitude);
                                    validCoordinates = latitudeValue >= -90 && latitudeValue <= 90
                                            && longitudeValue >= -180 && longitudeValue <= 180;
                                } catch (NumberFormatException e) {
                                    validCoordinates = false;
                                }
                                if (validCoordinates) {
                                    int notificationId = phoneNumber != null ? phoneNumber.hashCode() : 0;

                                    //notification

                                    NotificationCompat.Builder mynotif = new NotificationCompat.Builder(context,Utilities.CHANNEL_ID);
                                    mynotif.setContentTitle("Position recu");
                                    mynotif.setContentText("Appuiye pour voir sur map");
                                    mynotif.setSmallIcon(android.R.drawable.ic_dialog_map);
                                    mynotif.setAutoCancel(true);

                                    Intent i = new Intent(context, MapsActivity.class);
                                    i.putExtra("longitude", longitude);
                                    i.putExtra("latitude", latitude);

                                    PendingIntent pi = PendingIntent.getActivity(context,notificationId,i,
                                            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT );
                                    mynotif.setContentIntent(pi);
                                    //action


                                    //launch
                                    NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

                                    //creation de canal
                                    NotificationChannel canal = new NotificationChannel(Utilities.CHANNEL_ID,
                                            "canal pour notre app best locations",
                                            NotificationManager.IMPORTANCE_DEFAULT);
                                    notificationManager.createNotificationChannel(canal);
                                    notificationManager.notify(notificationId,mynotif.build());
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
