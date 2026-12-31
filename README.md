# MyBestLocation

Android application (Java / XML) for saving, sharing, and locating geographic
positions by **SMS** and through a remote **PHP/MySQL** server.

This project was built by modernizing the existing professor-provided
`MyBestLocation` base application, preserving its technical foundation
(`BottomNavigationView`, `HomeFragment`/`AddFragment`, `MySmsReceiver`,
`FusedLocationProviderClient`, `Utilities.REQUEST_SMS` / `RESPONSE_SMS`,
`MapsActivity`, `AsyncTask`, `JSONParser`, and the original PHP scripts),
while completing the missing CRUD operations and redesigning the UI.

> Academic project — "Cahier des charges: Projet Android — MyBestLocation"
> (2026–2027).

---

## Features

### Mandatory functionality
- **Full position management:** add, list, edit, and delete GPS positions
  (persisted server-side via PHP/MySQL).
- **Three ways to obtain a position:**
  1. *Current GPS* — one tap fills latitude/longitude from
     `FusedLocationProviderClient`.
  2. *Google Maps* — tap on the map to pick a location; the coordinates are
     returned to the add/edit form (nothing is saved automatically).
  3. *SMS* — send a location request by SMS; the other phone (running this
     app) automatically replies with its coordinates, shown as a
     notification that opens the position on Google Maps.
- **Map visualization:** saved/received positions are displayed with markers
  (`MapsActivity` + `SupportMapFragment` + `GoogleMap`).

### Extensions to the base project
- **Search** saved positions by name or phone number (live, client-side).
- **Favorites / pin:** star a position to pin it to the top of the list
  (stored locally in `SharedPreferences`; the server schema has no favorite
  column). A "Favorites only" chip filters the list.
- **Contacts tab:** loads the **phone's address book**
  (`ContactsContract`), and every contact has an **SMS button** that sends
  the location-request SMS to that number.
- **Redesigned UI:** Material 3 theme (light + dark), `RecyclerView` +
  `MaterialCardView` position/contact cards, outlined text fields, loading
  and empty states, system-bar/cutout insets, bottom navigation
  (Home · Add New · Contacts).

---

## Tech stack

| Layer | Technology |
|---|---|
| Android | Java 11, XML layouts + ViewBinding, minSdk 28 / targetSdk 37 |
| UI | Material Components 1.14 (Material 3), RecyclerView, CardView |
| Location | Google Play Services Location 21.4.0 (`FusedLocationProviderClient`) |
| Maps | Google Maps SDK 20.1.0 (`SupportMapFragment`, `GoogleMap`) |
| Networking | `AsyncTask` + hand-written `JSONParser` (`HttpURLConnection`) |
| Backend | PHP + MySQL (XAMPP used for development), `mysqli` |

---

## Project structure

```
BestPosition/
├── app/src/main/java/.../bestposition/
│   ├── MainActivity.java        # BottomNavigationView host (Home/Add/Contacts)
│   ├── HomeFragment.java        # Position list (RecyclerView), search, favorites,
│   │                            #   fetch/edit/delete/map actions, SMS request
│   ├── AddFragment.java         # Add/edit position form (Batch-3 validation),
│   │                            #   current-GPS autofill, map picker result
│   ├── ContactsFragment.java    # Phone contacts + per-contact SMS button
│   ├── PositionAdapter.java / ContactAdapter.java
│   ├── MapsActivity.java        # Display mode + location-selection mode
│   ├── MySmsReceiver.java       # SMS request -> GPS reply; reply -> notification
│   ├── JSONParser.java          # HTTP GET/POST + JSON helpers (original)
│   ├── Position.java            # Server model (idposition, pseudo, numero, lon/lat)
│   ├── PhoneContact.java        # Phone address-book model
│   └── Utilities.java           # SMS constants + server URLs (IP_SERVER)
└── servicephp/                  # PHP backend — copy into htdocs/
    ├── config.php               # DB connection variables
    ├── addposition.php          # (original) INSERT
    ├── getall.php               # (original) SELECT all
    ├── updateposition.php       # UPDATE by idposition (prepared statement)
    └── deleteposition.php       # DELETE by idposition (prepared statement)
```

---

## Backend setup (XAMPP)

1. Start **Apache** and **MySQL** in XAMPP.
2. Copy the `servicephp/` folder into `C:\xampp\htdocs\servicephp`.
3. Create the database and table (actual schema used by this project):

```sql
CREATE DATABASE locationdatabase;
USE locationdatabase;
CREATE TABLE position (
  idposition INT(11) NOT NULL AUTO_INCREMENT,
  longitude  VARCHAR(30) NOT NULL,
  latitude   VARCHAR(30) NOT NULL,
  numero     VARCHAR(11) NOT NULL,
  pseudo     VARCHAR(500) NOT NULL,
  PRIMARY KEY (idposition)
);
```

4. Check `servicephp/config.php` matches your local MySQL
   (user/password/database/host/port variables — local XAMPP defaults shown
   there; change them for any real hosting).
5. Smoke-test from the PC:

```bash
curl "http://127.0.0.1/servicephp/getall.php"
curl "http://127.0.0.1/servicephp/addposition.php?pseudo=Test&numero=123&longitude=10.5&latitude=36.5"
```

### API endpoints

| Endpoint | Method (Android) | Parameters | JSON response |
|---|---|---|---|
| `getall.php` | GET | — | `{success:1, positions:[{idposition,pseudo,numero,longitude,latitude}]}` or `{success:0, message}` |
| `addposition.php` | GET | `pseudo, numero, longitude, latitude` | `{success:1\|0}` |
| `updateposition.php` | POST (GET accepted) | `idposition, pseudo, numero, longitude, latitude` | `{success:1, message:"Position updated successfully"}` or `{success:0, message}` |
| `deleteposition.php` | POST (GET accepted) | `idposition` | `{success:1, message:"Position deleted successfully"}` or `{success:0, message}` |

The original `addposition.php`/`getall.php` are preserved as provided
(GET, interpolated SQL). The new update/delete scripts follow the same
conventions but use prepared statements, input/range validation, and a
JSON content-type header.

---

## Android setup

1. Open the project in Android Studio (JDK 11+, Gradle wrapper included)
   and let it sync.
2. **Google Maps key:** put your key in
   `app/src/main/AndroidManifest.xml` (`com.google.android.geo.API_KEY`)
   and restrict it (Android app: package name + SHA-1) in Google Cloud
   Console. The committed key is a development key.
3. **Server address:** set `IP_SERVER` in `Utilities.java`:
   - Emulator → `10.0.2.2` (reaches the PC's `localhost`)
   - Physical phone on the **same Wi-Fi** → the PC's LAN IPv4
     (e.g. `192.168.0.125`) — `localhost` on the phone is the phone itself!
   - Phone on the PC's mobile hotspot → the hotspot gateway (`192.168.137.1`)
   - Cleartext HTTP is enabled in the manifest for this local backend.
4. Run on a device/emulator. The first launch requests the runtime
   permissions below — tap **Allow**, including the local-network prompt.

### Runtime permissions
`SEND_SMS`, `RECEIVE_SMS`, `ACCESS_FINE/COARSE_LOCATION`,
`POST_NOTIFICATIONS`, `READ_CONTACTS`, and — required on Android 17 /
targetSdk 37+ to reach a private-IP server —
**`ACCESS_LOCAL_NETWORK`**. Denying location/SMS permissions closes the
app on the Home screen (original base behavior); denying local-network or
contacts permissions only degrades the affected feature (fetch toasts
"Server unavailable"; contacts show an empty state).

### SMS protocol
- Request (`Utilities.REQUEST_SMS`): `Envoyer moi votre position.`
- Reply (`Utilities.RESPONSE_SMS`): `Ma position est:#<longitude>#<latitude>`
- The receiving phone needs: this app installed (current build on both
  phones), SMS + location permissions granted, GPS enabled, and a cached
  location fix (`getLastLocation()`; open the app's GPS autofill once to
  cache one). It then replies automatically and the sender gets a
  notification that opens the position on the map.
- anyone who texts the exact request phrase to a phone running the app
  receives its coordinates (original professor mechanism — no whitelist).

---

## Testing status

- **PHP endpoints:** tested locally against the live database (add, getall,
  update, delete, invalid-id / missing-field / invalid-coordinate cases;
  verified no duplicates and unrelated records untouched).
- **Android:** compiles (`assembleDebug`); position fetching/listing and
  the phone-contacts screen verified on a physical device. SMS round-trip,
  GPS autofill, map picking, and edit/delete tap-throughs should be
  manually re-verified on device before a graded demo.

## Known limitations
- Server IP and Maps API key are hardcoded (see setup above).
- Favorites are stored only on the device (not synced to the server).
- Contacts are read-only (management = editing the related position).
- SMS-received positions are shown on the map but are not saved to the
  server list (original design).
- `numero` is limited to 11 characters by the server schema.
- The original `addposition.php`/`getall.php` keep their original
  (non-parameterized) implementation for compatibility.

## Suggested demo flow (for the presentation video)
1. App identity + navigation (Home / Add / Contacts, dark mode optional).
2. Home → Fetch Data → search by name/number → star a favorite (pins to top).
3. Add a position manually; add another via *Use my current GPS*; add a
   third via *Pick on map*.
4. Tap a card → **Edit** (change a field, Update) → **Delete** (confirm).
5. Contacts → tap **SMS** (or Home → enter a number → Send SMS) → the other
   phone auto-replies → tap the notification → marker on the map.
6. Show the app running against the local XAMPP backend (phpMyAdmin row
   changes after add/edit/delete).
