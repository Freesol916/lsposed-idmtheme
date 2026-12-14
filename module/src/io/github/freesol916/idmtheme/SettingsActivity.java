package io.github.freesol916.idmtheme;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 模块设置：自定义取色 + 圆角曲率滑块（默认 24dp，限位 0–48dp）。
 */
public class SettingsActivity extends Activity {

    /** 圆角曲率限位与默认值（dp）。 */
    private static final int RADIUS_MIN_DP = 0;
    private static final int RADIUS_MAX_DP = 48;
    private static final int RADIUS_DEFAULT_DP = 24;

    private static final String[] PRESETS = {
            "#6750A4", "#7D5260", "#00696D", "#386A20",
            "#0061A4", "#8E4EC6", "#B3261E", "#4A5C92"
    };

    private EditText hexInput;
    private Switch followSwitch;
    private View preview;
    private TextView previewText;
    private TextView radiusLabel;

    private int radiusDp = RADIUS_DEFAULT_DP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sp = getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE);
        radiusDp = clamp(sp.getInt("radius10", RADIUS_DEFAULT_DP * 10) / 10,
                RADIUS_MIN_DP, RADIUS_MAX_DP);

        int pad = dp(20);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("1DM+ 动态配色");
        title.setTextSize(24);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("作用域：idm.internet.download.manager.plus\n"
                + "跟随壁纸时使用系统 M3 Expressive 语义令牌；关闭后把下面的颜色应用到强调色与工具栏"
                + "（会自动压暗保证白字可读）。保存后直接推送给正在运行的 1DM+。");
        hint.setTextSize(14);
        hint.setPadding(0, 0, 0, dp(16));
        root.addView(hint);

        // ---------------- 圆角曲率 ----------------
        TextView section = new TextView(this);
        section.setText("弹窗圆角曲率（G2 连续曲率）");
        section.setTextSize(18);
        section.setPadding(0, dp(8), 0, dp(4));
        root.addView(section);

        radiusLabel = new TextView(this);
        radiusLabel.setTextSize(15);
        radiusLabel.setPadding(0, dp(4), 0, dp(4));
        root.addView(radiusLabel);

        SeekBar radiusBar = new SeekBar(this);
        radiusBar.setMax(RADIUS_MAX_DP - RADIUS_MIN_DP);
        radiusBar.setProgress(radiusDp - RADIUS_MIN_DP);
        root.addView(radiusBar);

        TextView limits = new TextView(this);
        limits.setText("范围 " + RADIUS_MIN_DP + "–" + RADIUS_MAX_DP + "dp"
                + " · 默认 " + RADIUS_DEFAULT_DP + "dp · 当前 " + radiusDp + "dp");
        limits.setTextSize(12);
        limits.setPadding(0, 0, 0, dp(8));
        root.addView(limits);

        radiusBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                radiusDp = RADIUS_MIN_DP + p;
                updateRadiusLabel();
                updatePreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });

        // ---------------- 配色 ----------------
        followSwitch = new Switch(this);
        followSwitch.setText("跟随壁纸动态配色");
        followSwitch.setChecked(sp.getBoolean(ConfigProvider.KEY_FOLLOW, true));
        followSwitch.setOnCheckedChangeListener((b, checked) -> updatePreview());
        root.addView(followSwitch);

        TextView label = new TextView(this);
        label.setText("自定义颜色（#RRGGBB）");
        label.setPadding(0, dp(16), 0, dp(4));
        root.addView(label);

        hexInput = new EditText(this);
        int saved = sp.getInt(ConfigProvider.KEY_COLOR, 0);
        hexInput.setText(saved == 0 ? "#6750A4" : String.format("#%06X", saved & 0xFFFFFF));
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        root.addView(hexInput);

        LinearLayout presets = new LinearLayout(this);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        presets.setPadding(0, dp(8), 0, dp(8));
        for (String hex : PRESETS) {
            View chip = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(34), dp(34));
            lp.setMargins(dp(3), 0, dp(3), 0);
            chip.setLayoutParams(lp);
            chip.setBackground(new SquircleDrawable(Color.parseColor(hex), dp(10), null));
            chip.setOnClickListener(v -> {
                hexInput.setText(hex);
                followSwitch.setChecked(false);
                updatePreview();
            });
            presets.addView(chip);
        }
        root.addView(presets);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, dp(8), 0, dp(16));
        Button save = new Button(this);
        save.setText("保存并应用");
        save.setOnClickListener(v -> save(false));
        Button follow = new Button(this);
        follow.setText("恢复跟随壁纸");
        follow.setOnClickListener(v -> save(true));
        buttons.addView(save);
        buttons.addView(follow);
        root.addView(buttons);

        preview = new View(this);
        preview.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));
        root.addView(preview);

        previewText = new TextView(this);
        previewText.setTextSize(16);
        previewText.setGravity(Gravity.CENTER);
        previewText.setPadding(0, dp(8), 0, 0);
        root.addView(previewText);

        setContentView(scroll);
        updateRadiusLabel();
        updatePreview();
    }

    private void updateRadiusLabel() {
        radiusLabel.setText("半径：" + radiusDp + "dp（" + (radiusDp * 3) + "px @480dpi）"
                + (radiusDp == RADIUS_DEFAULT_DP ? " · 默认" : ""));
    }

    private void updatePreview() {
        if (preview == null) {
            return;
        }
        int card = Palette.tokenColor(Palette.ROLE_SURFACE_HIGH);
        preview.setBackground(new SquircleDrawable(card, dp(radiusDp), null));
        boolean follow = followSwitch.isChecked();
        int color;
        if (follow) {
            color = Palette.tokenColor(Palette.ROLE_PRIMARY);
        } else {
            color = parseColor();
            if (color == 0) {
                color = 0xFF6750A4;
            }
            color = Palette.ensureWhiteText(color);
        }
        previewText.setText("预览：半径 " + radiusDp + "dp · n=4（超椭圆）");
        previewText.setTextColor(color);
    }

    private void save(boolean follow) {
        SharedPreferences.Editor e = getSharedPreferences(ConfigProvider.PREF, MODE_PRIVATE).edit();
        e.putInt("radius10", radiusDp * 10);
        if (follow) {
            e.putBoolean(ConfigProvider.KEY_FOLLOW, true);
            e.apply();
            followSwitch.setChecked(true);
            pushConfig(true, 0);
            Toast.makeText(this, "已恢复跟随壁纸", Toast.LENGTH_SHORT).show();
        } else {
            int color = parseColor();
            if (color == 0) {
                Toast.makeText(this, "颜色格式应为 #RRGGBB", Toast.LENGTH_SHORT).show();
                return;
            }
            e.putBoolean(ConfigProvider.KEY_FOLLOW, false);
            e.putInt(ConfigProvider.KEY_COLOR, color);
            e.apply();
            followSwitch.setChecked(false);
            pushConfig(false, color);
            Toast.makeText(this, "已保存，重新打开弹窗即生效", Toast.LENGTH_SHORT).show();
        }
        updatePreview();
    }

    /** 定向广播给目标 App（模块 App 能看到它，目标进程注册了接收器）。 */
    private void pushConfig(boolean follow, int color) {
        try {
            android.content.Intent i = new android.content.Intent("io.github.freesol916.idmtheme.CONFIG");
            i.setPackage("idm.internet.download.manager.plus");
            i.putExtra("follow", follow);
            i.putExtra("color", color);
            i.putExtra("radius10", radiusDp * 10);
            sendBroadcast(i);
        } catch (Throwable ignored) {
        }
    }

    private int parseColor() {
        try {
            String s = hexInput.getText().toString().trim();
            if (!s.startsWith("#")) {
                s = "#" + s;
            }
            if (s.length() != 7) {
                return 0;
            }
            return Color.parseColor(s);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
