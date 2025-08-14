package com.businesselitesafrica;


import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.businesselitesafrica.databinding.ActivityMainBinding;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.ironsource.mediationsdk.IronSource;


import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private List<Post> postList;
    private PostsAdapter adapter;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private AdView adView;

    private InterstitialAd interstitialAd;
    private RewardedAd mRewardedAd;
    private boolean isRewardedLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        IronSource.init(this, "2212c4b9d", IronSource.AD_UNIT.REWARDED_VIDEO, IronSource.AD_UNIT.INTERSTITIAL);


        // Initialize AdMob
        MobileAds.initialize(this, initializationStatus -> {});
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }


        // Load Banner Ad
        adView = findViewById(R.id.banner_ad_view);
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        // Load Interstitial Ad
        loadInterstitialAd();
        loadRewardedAd();


        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        binding.toolbar.setNavigationIcon(null);

        drawerLayout = binding.drawerLayout;
        navigationView = binding.navigationView;
        bottomNavigationView = findViewById(R.id.bottom_nav);

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                fetchNormalPosts();
                return true;

            } else if (itemId == R.id.nav_profile) {
                if (mRewardedAd != null) {
                    mRewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            loadRewardedAd(); // Reload ad for next time
                            showComingSoon("Profile");
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(AdError adError) {
                            showComingSoon("Profile");
                            loadRewardedAd();
                        }
                    });

                    mRewardedAd.show(MainActivity.this, rewardItem -> {
                        loadRewardedAd();
                        // Optional: handle the reward
                    });
                } else {
                    showComingSoon("Profile");
                }
                return true;

            } else if (itemId == R.id.nav_menu) {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
                return true;
            }

            return false;
        });


        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        Log.d("FCM Token", token);
                        // Save/send to your server if needed
                    }
                });


        FirebaseMessaging.getInstance().subscribeToTopic("all")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Subscribed to topic: all");
                    }
                });



        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("postId")) {
            String postId = intent.getStringExtra("postId");
            // Load post via WordPress API and show in WebView or detail activity
        }


        // RecyclerView Setup
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        postList = new ArrayList<>();
        adapter = new PostsAdapter(this, postList);
        binding.recyclerView.setAdapter(adapter);

        fetchNormalPosts();
        setupCategoryButtons();
        setupSearchView();

        // Drawer Navigation
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fetchNormalPosts();
            } else if (id == R.id.category_business) {
                fetchPosts(750075730);
            } else if (id == R.id.category_sports) {
                fetchPosts(489461);
            } else if (id == R.id.category_tech) {
                fetchPosts(253472603);
            } else if (id == R.id.category_lifestyle) {
                fetchPosts(278);
            } else if (id == R.id.category_entertainment) {
                fetchPosts(750075732);
            } else if (id == R.id.category_billionaires) {
                fetchPosts(68603);
            } else if (id == R.id.category_under40) {
                fetchPosts(750075970);
            } else if (id == R.id.nav_about) {
                showAbout();
            } else if (id == R.id.nav_ui_mode) {
                toggleUIMode();
            } else if (id == R.id.nav_share_app) {
                shareApp();
            } else if (id == R.id.nav_contact) {
                contactUs();
            } else if (id == R.id.nav_setting) {
                showComingSoon("Settings");
            } else {
                Toast.makeText(this, "Unknown menu item selected", Toast.LENGTH_SHORT).show();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    // Load interstitial ad
    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "ca-app-pub-7008705915557363/6352762101", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitialAd = ad;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        interstitialAd = null;
                    }
                });
    }

    private void loadRewardedAd() {
        if (isRewardedLoading || mRewardedAd != null) return;

        isRewardedLoading = true;
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, "ca-app-pub-7008705915557363/3304218511", adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                mRewardedAd = rewardedAd;
                isRewardedLoading = false;
                loadRewardedAd();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mRewardedAd = null;
                isRewardedLoading = false;
                loadRewardedAd();
            }
        });
    }


    // Updated category buttons with interstitial logic on btn1 and btn3
    private void setupCategoryButtons() {
        binding.btn1.setOnClickListener(v -> {
            if (interstitialAd != null) {
                interstitialAd.show(MainActivity.this);
                interstitialAd.setFullScreenContentCallback(new com.google.android.gms.ads.FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        loadInterstitialAd(); // reload for next time
                        fetchNormalPosts();
                    }
                });
            } else {
                fetchNormalPosts();
                loadRewardedAd();
            }
        });

        binding.btn2.setOnClickListener(v -> fetchPosts(750075730));

        binding.btn3.setOnClickListener(v -> fetchPosts(489461));

        binding.btn4.setOnClickListener(v -> fetchPosts(253472603));
        binding.btn5.setOnClickListener(v -> fetchPosts(278));

        binding.btn6.setOnClickListener(v ->
        {
            if (interstitialAd != null) {
                interstitialAd.show(MainActivity.this);
                interstitialAd.setFullScreenContentCallback(new com.google.android.gms.ads.FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        loadInterstitialAd(); // reload for next time
                        loadRewardedAd();
                        fetchPosts(750075732);;
                    }
                });
            } else {
                fetchPosts(750075732);;
            }
        });
        binding.btn7.setOnClickListener(v -> fetchPosts(68603));
        binding.btn8.setOnClickListener(v -> fetchPosts(750075970));
    }


    private void fetchNormalPosts() {
        WordPressAPI api = RetrofitClient.getClient().create(WordPressAPI.class);
        api.getPosts().enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    postList.clear();
                    postList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch posts", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchPosts(int categoryId) {
        WordPressAPI api = RetrofitClient.getClient().create(WordPressAPI.class);
        api.getPostsByCategory(categoryId).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    postList.clear();
                    postList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch posts", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchPostsBySearch(String query) {
        WordPressAPI api = RetrofitClient.getClient().create(WordPressAPI.class);
        api.getPostsBySearch(query).enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    postList.clear();
                    postList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "No results found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                fetchPostsBySearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void showAbout() {
        new AlertDialog.Builder(this)
                .setTitle("About")
                .setMessage("Business Elites Africa is your go-to source for the latest news and updates on business, technology, and lifestyle.\n\nContact us: info@businesselitesafrica.com\n\n Call us: +234 7043729307")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }

    private void showComingSoon(String feature) {
        new AlertDialog.Builder(this)
                .setTitle(feature + " Coming Soon")
                .setMessage(feature + " feature is coming soon. Stay tuned!")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }

    private void toggleUIMode() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        int newNightMode = (currentNightMode == Configuration.UI_MODE_NIGHT_YES)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES;
        AppCompatDelegate.setDefaultNightMode(newNightMode);
    }

    private void shareApp() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Check out Business Elites Africa");
        intent.putExtra(Intent.EXTRA_TEXT, "Download the Business Elites News app from https://play.google.com/store/apps/details?id=com.businesselitesafrica");
        startActivity(Intent.createChooser(intent, "Share via"));
    }

    private void contactUs() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:info@businesselitesafrica.com"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "App Feedback / Support");
        startActivity(Intent.createChooser(emailIntent, "Send Email"));
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            drawerLayout.openDrawer(GravityCompat.START);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    //  Lifecycle support for AdView
    @Override
    protected void onPause() {
        if (adView != null) adView.pause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adView != null) adView.resume();
    }

    @Override
    protected void onDestroy() {
        if (adView != null) adView.destroy();
        super.onDestroy();
    }
}


