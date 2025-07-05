package com.innovationIT.fulgazipilotassociation.activity;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import android.Manifest;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.messaging.FirebaseMessaging;
import com.innovationIT.fulgazipilotassociation.fragments.Role_assign;
import com.innovationIT.fulgazipilotassociation.utils.SessionManager;
import com.innovationIT.fulgazipilotassociation.classess.CommitteeList;
import com.innovationIT.fulgazipilotassociation.R;
import com.innovationIT.fulgazipilotassociation.classess.member_list;
import com.innovationIT.fulgazipilotassociation.fragments.BillFragment;
import com.innovationIT.fulgazipilotassociation.fragments.ProfileFragment;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;
    private static final String TAG = "MainActivity";
    private View homeContent;
    private BottomNavigationView bottomNav;
    private Fragment fragment;
    static SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize sessionManager with correct context
        sessionManager = new SessionManager(this);

        setupBottomNavigation();

        // Initialize all card views
        CardView profileCard = findViewById(R.id.profile_card);
        CardView accountCard = findViewById(R.id.account_card);
        CardView comityCard = findViewById(R.id.comity_card);
        CardView memberCard = findViewById(R.id.member_card);
        CardView eventCard = findViewById(R.id.event_card);
        CardView invoiceCard = findViewById(R.id.invoice_card);
        CardView waitingList = findViewById(R.id.waiting_mem_CV);
        CardView noticeCard = findViewById(R.id.send_notice_CV);
        CardView complainCard = findViewById(R.id.complain_CV);


        // Request notification permission if Android 13 or above (paste it inside onCreate method)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission();
        } else {
            // For earlier versions, directly initialize FCM
            initializeFCM();
        }


        // Set click listeners for dashboard cards
        profileCard.setOnClickListener(v -> {
            int userType = sessionManager.getUserType();
            if (userType == 2 && userType == 3) {
                Intent intent = new Intent(MainActivity.this, MemberProfile.class);
                startActivity(intent);
            } else if (userType == 1) {  // Admin users (type 1) - show general profile fragment
                // Admin users don't have a specific profile API, so show the general profile fragment
                homeContent.setVisibility(View.GONE);
                View mainFragment = findViewById(R.id.mainFragment);
                mainFragment.setVisibility(View.VISIBLE);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.mainFragment, new ProfileFragment())
                        .commit();
                bottomNav.setSelectedItemId(R.id.nav_profile);

            } else {
                Toast.makeText(this, "Unknown user type", Toast.LENGTH_SHORT).show();
            }
        });

        accountCard.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AccountActivity.class));
            //Toast.makeText(this, "", Toast.LENGTH_SHORT).show();
        });

        comityCard.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CommitteeList.class));
            //Toast.makeText(this, "Comity List clicked", Toast.LENGTH_SHORT).show();
        });

        memberCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,member_list.class);
            intent.putExtra("is_active",1);
            startActivity(intent);
        });

        eventCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EventActivity.class);
            startActivity(intent);
        });

        invoiceCard.setOnClickListener(v -> {
           Intent intent = new Intent(MainActivity.this, TransactionActivity.class);
           startActivity(intent);
            Toast.makeText(this, "Your invoices here ", Toast.LENGTH_SHORT).show();
        });

        waitingList.setOnClickListener(v -> {
           Intent intent = new Intent(MainActivity.this, Waiting_memberList.class);
           startActivity(intent);
            Toast.makeText(this, "Waiting members ", Toast.LENGTH_SHORT).show();
        });
        complainCard.setOnClickListener(v -> {
           Intent intent = new Intent(MainActivity.this, NewCommittee.class);
           startActivity(intent);
            Toast.makeText(this, "Make your complain.", Toast.LENGTH_SHORT).show();
        });
        noticeCard.setOnClickListener(v -> {
           Intent intent = new Intent(MainActivity.this, NoticeActivity.class);
           startActivity(intent);
            Toast.makeText(this, "Notices", Toast.LENGTH_SHORT).show();
        });

        // Meeting links section
        View gMeetCard = findViewById(R.id.g_meet);
        View zoomCard = findViewById(R.id.zoom);
        View whatsappCard = findViewById(R.id.whatsApp);
        View facebookCard = findViewById(R.id.facebook);

        gMeetCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String meetLink = "https://meet.google.com";
                Goto(meetLink);
            }
        });

        zoomCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String zoomLink = "https://zoom.us/join";
                Goto(zoomLink);
            }
        });

        whatsappCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String whatsappLink = "https://wa.me/+8801823396739";
                Goto(whatsappLink);
            }
        });

        facebookCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String facebookLink = "https://www.facebook.com/groups/pilotian2007";
                Goto(facebookLink);
            }
        });



        // Web links section 
        View nidServiceCard = findViewById(R.id.nidService);
        View govWebsiteCard = findViewById(R.id.govService);
        View emergencyCard = findViewById(R.id.hopitalService);
        View fireServiceCard = findViewById(R.id.fireService);
        View memberListCard = findViewById(R.id.serviceTab);

        nidServiceCard.setOnClickListener(v -> {
            String nidLink = "https://services.nidw.gov.bd/nid-pub/";
            openLink(nidLink);
        });

        govWebsiteCard.setOnClickListener(v -> {
            String govLink = "https://bangladesh.gov.bd/";
            openLink(govLink);
        });

        emergencyCard.setOnClickListener(v -> {
            String emergencyLink = "https://www.dghs.gov.bd/";
            openLink(emergencyLink);
        });

        fireServiceCard.setOnClickListener(v -> {
            String fireServiceLink = "http://fireservice.fulgazi.feni.gov.bd/";
            openLink(fireServiceLink);
        });

        memberListCard.setOnClickListener(v -> {
            // TODO: Navigate to member list activity
            Toast.makeText(this, "Member will show", Toast.LENGTH_SHORT).show();
        });
    }

    private void Goto(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open link", Toast.LENGTH_SHORT).show();
        }
    }
    private void openLink(String url) {
        try {
            Intent intent = new Intent(this, WebViewActivity.class);
            intent.putExtra("url", url);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open link", Toast.LENGTH_SHORT).show();
        }
    }

    //necessary methods

    private void requestNotificationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
        } else {
            // Permission already granted
            initializeFCM();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                initializeFCM();
            } else {
                // Permission denied
                Log.e(TAG, "Notification permission denied.");
            }
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void setupBottomNavigation() {
        bottomNav = findViewById(R.id.bottom_nav);
        homeContent = findViewById(R.id.home_content);
        View mainFragment = findViewById(R.id.mainFragment);

        // Set default selection
        bottomNav.setSelectedItemId(R.id.nav_home);
        homeContent.setVisibility(View.VISIBLE);
        mainFragment.setVisibility(View.GONE);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                homeContent.setVisibility(View.VISIBLE);
                mainFragment.setVisibility(View.GONE);
                Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.mainFragment);
                if (currentFragment != null) {
                    getSupportFragmentManager()
                            .beginTransaction()
                            .remove(currentFragment)
                            .commit();
                }
                return true;
            } else if (itemId == R.id.nav_profile) {
                homeContent.setVisibility(View.GONE);
                mainFragment.setVisibility(View.VISIBLE);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.mainFragment, new ProfileFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_pay) {
                homeContent.setVisibility(View.GONE);
                mainFragment.setVisibility(View.VISIBLE);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.mainFragment, new BillFragment())
                        .commit();
                return true;
            } else if (itemId == R.id.nav_role) {
                homeContent.setVisibility(View.GONE);
                mainFragment.setVisibility(View.VISIBLE);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.mainFragment, new Role_assign())
                        .commit();
                return true;
            }
            return false;
        });
    }



//for initialization of FCM TOKEN

    private void initializeFCM() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    Log.d(TAG, "FCM Token: " + token);
                });


    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}