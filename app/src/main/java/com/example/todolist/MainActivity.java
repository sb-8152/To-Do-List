package com.example.todolist;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.todolist.data.SessionManager;
import com.example.todolist.databinding.ActivityMainBinding;

/**
 * 登录后的主宿主：顶部标题栏 + 五个 Fragment + 底部导航。
 */
public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "selected_tab";
    private static final int[] TABS = {
            R.id.nav_todo, R.id.nav_timeline, R.id.nav_categories,
            R.id.nav_stats, R.id.nav_settings
    };

    private ActivityMainBinding binding;
    private int currentTab;
    private OnBackPressedCallback backCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        SessionManager sessionManager = SessionManager.getInstance(this);
        if (!sessionManager.isLoggedIn()) {
            openLogin();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            binding.header.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNav.setPadding(bars.left, 0, bars.right, bars.bottom);
            int extraBottom = Math.max(0, ime.bottom - bars.bottom);
            binding.fragmentContainer.setPadding(bars.left, 0, bars.right, extraBottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());

        backCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                binding.bottomNav.setSelectedItemId(R.id.nav_todo);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backCallback);

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id != currentTab) {
                selectTab(id);
            }
            return true;
        });

        int startTab = savedInstanceState == null
                ? R.id.nav_todo
                : savedInstanceState.getInt(KEY_TAB, R.id.nav_todo);
        if (binding.bottomNav.getSelectedItemId() != startTab) {
            binding.bottomNav.setSelectedItemId(startTab);
        } else {
            selectTab(startTab);
        }
    }

    private void selectTab(int itemId) {
        if (itemId == currentTab) {
            return;
        }
        currentTab = itemId;
        binding.headerTitle.setText(titleResFor(itemId));
        binding.bottomNav.getMenu().findItem(itemId).setChecked(true);

        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.setReorderingAllowed(true);
        for (int tab : TABS) {
            Fragment existing = fragmentManager.findFragmentByTag(tagFor(tab));
            if (existing != null) {
                transaction.hide(existing);
            }
        }
        String tag = tagFor(itemId);
        Fragment target = fragmentManager.findFragmentByTag(tag);
        if (target == null) {
            target = createFragment(itemId);
            transaction.add(R.id.fragmentContainer, target, tag);
        } else {
            transaction.show(target);
        }
        transaction.commitNow();

        if (backCallback != null) {
            backCallback.setEnabled(itemId != R.id.nav_todo);
        }
    }

    private Fragment createFragment(int itemId) {
        if (itemId == R.id.nav_timeline) {
            return new TimelineFragment();
        }
        if (itemId == R.id.nav_categories) {
            return new CategoriesFragment();
        }
        if (itemId == R.id.nav_stats) {
            return new StatsFragment();
        }
        if (itemId == R.id.nav_settings) {
            return new SettingsFragment();
        }
        return new TodoFragment();
    }

    private static String tagFor(int itemId) {
        return "tab_" + itemId;
    }

    private int titleResFor(int itemId) {
        if (itemId == R.id.nav_timeline) {
            return R.string.header_timeline_title;
        }
        if (itemId == R.id.nav_categories) {
            return R.string.header_categories_title;
        }
        if (itemId == R.id.nav_stats) {
            return R.string.header_stats_title;
        }
        if (itemId == R.id.nav_settings) {
            return R.string.header_settings_title;
        }
        return R.string.header_todo_title;
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onSaveInstanceState(@androidx.annotation.NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab == 0 ? R.id.nav_todo : currentTab);
    }
}
