package akram.hassainia.bestposition;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import akram.hassainia.bestposition.databinding.FragmentContactsBinding;

public class ContactsFragment extends Fragment {

    FragmentContactsBinding binding;
    ContactAdapter adapter;
    PhoneContact pendingSmsContact;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentContactsBinding.inflate(inflater);

        adapter = new ContactAdapter(contact -> sendSms(contact));
        binding.rvContacts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvContacts.setAdapter(adapter);

        binding.btnRefreshContacts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                refreshContacts();
            }
        });

        refreshContacts();

        return binding.getRoot();
    }

    private void refreshContacts() {
        if (getContext() == null) {
            return;
        }
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, 3);
            return;
        }
        LoadPhoneContacts task = new LoadPhoneContacts(getContext().getContentResolver());
        task.execute();
    }

    private void sendSms(PhoneContact contact) {
        if (getContext() == null) {
            return;
        }
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            pendingSmsContact = contact;
            requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 4);
            return;
        }
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(contact.number, null, Utilities.REQUEST_SMS, null, null);
            Toast.makeText(getContext(), "Location request sent to " + contact.name, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Cannot send SMS. Check SMS permission.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 3) {
            boolean granted = false;
            for (int i = 0; i < grantResults.length && i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED
                        && permissions[i].equals(Manifest.permission.READ_CONTACTS)) {
                    granted = true;
                    break;
                }
            }
            if (granted) {
                refreshContacts();
            } else if (isAdded() && getContext() != null) {
                Toast.makeText(getContext(), "Contacts permission denied. Cannot load phone contacts.", Toast.LENGTH_SHORT).show();
                if (binding != null) {
                    binding.tvContactsEmpty.setVisibility(View.VISIBLE);
                }
            }
        } else if (requestCode == 4) {
            boolean granted = false;
            for (int i = 0; i < grantResults.length && i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED
                        && permissions[i].equals(Manifest.permission.SEND_SMS)) {
                    granted = true;
                    break;
                }
            }
            if (granted && pendingSmsContact != null) {
                PhoneContact contact = pendingSmsContact;
                pendingSmsContact = null;
                sendSms(contact);
            } else if (isAdded() && getContext() != null) {
                pendingSmsContact = null;
                Toast.makeText(getContext(), "SMS permission denied. Cannot send location request.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    class LoadPhoneContacts extends AsyncTask {

        ArrayList<PhoneContact> data = new ArrayList<>();
        String errorMessage;
        final ContentResolver resolver;

        LoadPhoneContacts(ContentResolver resolver) {
            this.resolver = resolver;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (binding != null) {
                binding.pbContactsLoading.setVisibility(View.VISIBLE);
                binding.btnRefreshContacts.setEnabled(false);
            }
        }

        @Override
        protected Object doInBackground(Object[] objects) {
            Cursor cursor = null;
            try {
                String[] projection = new String[]{
                        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER,
                };
                cursor = resolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        projection, null, null,
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC");
                if (cursor != null) {
                    Set<String> seen = new HashSet<>();
                    while (cursor.moveToNext()) {
                        long contactId = cursor.getLong(0);
                        String name = cursor.getString(1);
                        String number = cursor.getString(2);
                        if (number == null || number.trim().isEmpty()) {
                            continue;
                        }
                        number = number.trim();
                        if (!seen.add(contactId + "|" + number)) {
                            continue;
                        }
                        if (name == null || name.trim().isEmpty()) {
                            name = "Unknown";
                        }
                        data.add(new PhoneContact(contactId, name, number));
                    }
                }
            } catch (Exception e) {
                errorMessage = "Cannot read phone contacts";
                data.clear();
            } finally {
                if (cursor != null) {
                    cursor.close();
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o) {
            if (!isAdded() || getView() == null || binding == null) {
                return;
            }
            binding.pbContactsLoading.setVisibility(View.GONE);
            binding.btnRefreshContacts.setEnabled(true);
            if (errorMessage != null) {
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
            } else {
                adapter.setContacts(data);
                binding.tvContactsEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
            }
        }
    }
}
