package com.example.mazecommandapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private MazeView mazeView;
    private MaterialButton btnUp, btnDown, btnLeft, btnRight;
    private MaterialButton btnStartGame, btnSettings;
    private PreferencesHelper prefsHelper;
    private List<ColorCommand> colorCommands;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 强制浅色模式
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 隐藏ActionBar获得更多空间
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        prefsHelper = new PreferencesHelper(this);
        colorCommands = prefsHelper.getColorCommands();

        initViews();
        setupListeners();

        showMazeConfigDialog();
    }

    private void initViews() {
        mazeView = findViewById(R.id.mazeView);
        btnUp = findViewById(R.id.btnUp);
        btnDown = findViewById(R.id.btnDown);
        btnLeft = findViewById(R.id.btnLeft);
        btnRight = findViewById(R.id.btnRight);
        btnStartGame = findViewById(R.id.btnStartGame);
        btnSettings = findViewById(R.id.btnSettings);
    }

    private void setupListeners() {
        btnUp.setOnClickListener(v -> mazeView.movePlayer(0, -1));
        btnDown.setOnClickListener(v -> mazeView.movePlayer(0, 1));
        btnLeft.setOnClickListener(v -> mazeView.movePlayer(-1, 0));
        btnRight.setOnClickListener(v -> mazeView.movePlayer(1, 0));

        btnStartGame.setOnClickListener(v -> showMazeConfigDialog());

        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        mazeView.setOnCellEnterListener(this::showCommandDialog);

        mazeView.setOnMazeCompleteListener(() -> {
            runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                View dialogView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.dialog_command, null);

                TextView commandContent = dialogView.findViewById(R.id.commandContent);
                Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);

                commandContent.setText("🎉 恭喜你成功走出迷宫！\n\n你完成了所有挑战，真是太棒了！");

                AlertDialog dialog = builder.setView(dialogView)
                        .setCancelable(false)
                        .create();

                btnConfirm.setOnClickListener(v -> {
                    dialog.dismiss();
                    showMazeConfigDialog();
                });

                dialog.show();
            });
        });
    }

    private void showMazeConfigDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_maze_config, null);

        TextInputEditText etMazeSize = dialogView.findViewById(R.id.etMazeSize);
        TextInputEditText etColoredPercent = dialogView.findViewById(R.id.etColoredPercent);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnStart = dialogView.findViewById(R.id.btnStart);

        AlertDialog dialog = builder.setView(dialogView).create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnStart.setOnClickListener(v -> {
            String sizeStr = etMazeSize.getText().toString().trim();
            String percentStr = etColoredPercent.getText().toString().trim();

            if (sizeStr.isEmpty() || percentStr.isEmpty()) {
                Toast.makeText(this, "请填写所有字段", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int size = Integer.parseInt(sizeStr);
                int percent = Integer.parseInt(percentStr);

                if (size < 5 || size > 20) {
                    Toast.makeText(this, "迷宫大小必须在5到20之间", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (percent < 0 || percent > 80) {
                    Toast.makeText(this, "彩色方块占比必须在0到80之间", Toast.LENGTH_SHORT).show();
                    return;
                }

                mazeView.generateMaze(size, percent);
                dialog.dismiss();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "请输入有效的数字", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showCommandDialog(int colorIndex) {
        if (colorIndex < 0 || colorIndex >= colorCommands.size()) {
            return;
        }

        ColorCommand command = colorCommands.get(colorIndex);

        runOnUiThread(() -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = LayoutInflater.from(this)
                    .inflate(R.layout.dialog_command, null);

            TextView commandContent = dialogView.findViewById(R.id.commandContent);
            Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);

            commandContent.setText(command.getCommand());

            AlertDialog dialog = builder.setView(dialogView)
                    .setCancelable(false)
                    .create();

            btnConfirm.setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        colorCommands = prefsHelper.getColorCommands();
    }
}