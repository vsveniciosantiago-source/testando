package com.sampmobile.game.launcher;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import com.sampmobile.game.launcher.NotificacoesActivity;

import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.tabs.TabLayout;
import com.sampmobile.game.R;
import com.sampmobile.game.launcher.data.Config;
import com.sampmobile.game.launcher.fragments.DonateFragment;
import com.sampmobile.game.launcher.fragments.FaqFragment;
import com.sampmobile.game.launcher.fragments.HomeFragment;
import com.sampmobile.game.launcher.fragments.NewsFragment;
import com.sampmobile.game.launcher.fragments.SettingsFragment;
import com.sampmobile.game.launcher.util.ConfigValidator;
import com.sampmobile.game.launcher.util.SAMPServerInfo;
import com.sampmobile.game.launcher.util.Util;
import com.sampmobile.game.launcher.util.ViewPagerWithoutSwipe;
import com.sampmobile.game.main.SAMP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Objects;

public class MainActivity extends SampActivity {

    public int[] tabImages = {
            R.drawable.ic_home_off,
            R.drawable.ic_faq_off,
            R.drawable.ic_newspaper_off,
            R.drawable.ic_shop_off,
            R.drawable.ic_settings_off
    };
    public int[] tabSelectedImages = {
            R.drawable.ic_home_on,
            R.drawable.ic_faq_on,
            R.drawable.ic_newspaper_on,
            R.drawable.ic_shop_on,
            R.drawable.ic_settings_on
    };

    public static ArrayList<SAMPServerInfo> mServersFavouriteList = new ArrayList<>();

    boolean bAdsInitialized = false;
    int online;

    public int theme;

    public int getOnline() {
        return online;
    }

    public void setOnline(int online) {
        this.online = online;
    }

    public void startGta() {
        startActivity(new Intent(this, SAMP.class));
        finish();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        Config.mainContext = this;

        mServersFavouriteList = new ArrayList<>();
        ConfigValidator.validateConfigFiles(this);

        File file = new File(getExternalFilesDir(null) + "/download/update.apk");
        file.getParentFile().mkdirs();
        if (file.exists()) {
            file.delete();
        }

        boolean theme = mPref.getBoolean("theme", false);
        changeTheme(theme);

        FragmentManager fm = getSupportFragmentManager();
        ViewPagerAdapter sa = new ViewPagerAdapter(fm);
        ViewPagerWithoutSwipe pa = findViewById(R.id.fragment_place);
        pa.setAdapter(sa);

        TabLayout tabLayout = findViewById(R.id.constraintLayout);
        tabLayout.setupWithViewPager(pa);

        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            View inflate = LayoutInflater.from(this).inflate(R.layout.tablayout_item, (ViewGroup) tabLayout, false);
            ImageView image = inflate.findViewById(R.id.imageView2);
            image.setBackgroundResource(tabImages[i]);
            Objects.requireNonNull(tabLayout.getTabAt(i)).setCustomView(inflate);
        }

        tabLayout.clearOnTabSelectedListeners();
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                pa.setCurrentItem(tab.getPosition(), true);
                ((ImageView) tab.getCustomView().findViewById(R.id.imageView2))
                        .setBackgroundResource(tabSelectedImages[tab.getPosition()]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                ((ImageView) tab.getCustomView().findViewById(R.id.imageView2))
                        .setBackgroundResource(tabImages[tab.getPosition()]);
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        ((ImageView) tabLayout.getTabAt(0).getCustomView().findViewById(R.id.imageView2))
                .setBackgroundResource(tabSelectedImages[0]);

        // ✅ Botão de configurações
        ImageButton btnConfig = findViewById(R.id.btn_configuracoes);
        btnConfig.setOnClickListener(v -> {
            pa.setCurrentItem(4, true);
            tabLayout.getTabAt(4).select();
        });

        // ✅ Botão de notificações
        ImageButton btnNotif = findViewById(R.id.btn_notificacoes);
        btnNotif.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NotificacoesActivity.class);
            startActivity(intent);
        });

        // ✅ Botão Instagram
        ImageButton btnInsta = findViewById(R.id.btn_instagram);
        btnInsta.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/diguin001?igsh=c2s1dmVzdnR3dzRr"));
            startActivity(i);
        });

        // ✅ Botão Discord
        ImageButton btnDiscord = findViewById(R.id.btn_discord);
        btnDiscord.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/WCtMgDXY"));
            startActivity(i);
        });

        // ⚠️ IMPORTANTE: o botão invisível "voltar ao Home" está no SettingsFragment
        // Ele deve chamar o método abaixo:

        // Exemplo de chamada:
        // ((MainActivity)getActivity()).goToHome();

        // ✅ Carregar as notícias
        Volley.newRequestQueue(this).add(new StringRequest(
                "http://177.155.199.185/apigua/files/news_config.json",
                response -> {
                    String response1;
                    try {
                        byte[] u = response.getBytes("ISO-8859-1");
                        response1 = new String(u, "UTF-8");
                    } catch (UnsupportedEncodingException e) {
                        throw new RuntimeException(e);
                    }

                    try {
                        JSONObject jsonObject = new JSONObject(response1);
                        JSONArray jsonArray = jsonObject.getJSONArray("news");
                        Config.mNewsDescription = new String[jsonArray.length()];
                        Config.mNewsTitle = new String[jsonArray.length()];
                        Config.mNewsImage = new String[jsonArray.length()];
                        Config.mBitmap = new Bitmap[jsonArray.length()];

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject item = jsonArray.getJSONObject(i);
                            Config.mNewsDescription[i] = item.getString("description");
                            Config.mNewsImage[i] = item.getString("image");
                            Config.mNewsTitle[i] = item.getString("title");
                            new Util.LoadNewsImage(i).execute(Config.mNewsImage[i]);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                },
                error -> {
                    // erro no Volley
                }
        ));
    }

    public void changeTheme(boolean theme) {
        if (theme)
            findViewById(R.id.main_layout).setBackgroundResource(R.drawable.bg_blue);
        else
            findViewById(R.id.main_layout).setBackgroundResource(R.drawable.bg_red);
    }

    public class ViewPagerAdapter extends FragmentPagerAdapter {
        public ViewPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0: return new HomeFragment();
                case 1: return new FaqFragment();
                case 2: return new NewsFragment();
                case 3: return new DonateFragment();
                case 4: return new SettingsFragment();
                default: return new HomeFragment();
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    }

        @Override
    public void onBackPressed() {
        ViewPagerWithoutSwipe pager = findViewById(R.id.fragment_place);
        TabLayout tabLayout = findViewById(R.id.constraintLayout);

        if (pager.getCurrentItem() != 0) {
            // Se não está no HomeFragment, volta pra lá
            pager.setCurrentItem(0, true);
            tabLayout.getTabAt(0).select();
        } else {
            // Se já está no HomeFragment, fecha o app normalmente
            super.onBackPressed();
        }
    }
}

