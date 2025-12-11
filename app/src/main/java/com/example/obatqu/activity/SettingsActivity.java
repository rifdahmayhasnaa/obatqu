package com.example.obatqu.activity;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;
import com.example.obatqu.R;

public class SettingsActivity extends AppCompatActivity {

    private RadioGroup rgTheme;
    private RadioButton rbSystem, rbLight, rbDark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setings);

        rgTheme = findViewById(R.id.rg_theme);
        rbSystem = findViewById(R.id.rb_system);
        rbLight = findViewById(R.id.rb_light);
        rbDark = findViewById(R.id.rb_dark);

        // Load saved theme
        int savedTheme = com.example.obatqu.utils.ThemeHelper.getSavedTheme(this);
        switch (savedTheme) {
            case 0:
                rbSystem.setChecked(true);
                break;
            case 1:
                rbLight.setChecked(true);
                break;
            case 2:
                rbDark.setChecked(true);
                break;
        }

        // Listen to theme changes
        rgTheme.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_system) {
                com.example.obatqu.utils.ThemeHelper.saveTheme(this, 0);
            } else if (checkedId == R.id.rb_light) {
                com.example.obatqu.utils.ThemeHelper.saveTheme(this, 1);
            } else if (checkedId == R.id.rb_dark) {
                com.example.obatqu.utils.ThemeHelper.saveTheme(this, 2);
            }
        });
    }
}