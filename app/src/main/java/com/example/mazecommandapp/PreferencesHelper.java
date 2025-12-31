package com.example.mazecommandapp;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据持久化助手类
 * 使用SharedPreferences存储颜色指令配置
 */
public class PreferencesHelper {
    private static final String PREF_NAME = "MazeCommandPrefs";
    private static final String KEY_COLOR_COMMANDS = "color_commands";
    private SharedPreferences prefs;
    private Gson gson;

    public PreferencesHelper(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    /**
     * 保存颜色指令列表
     */
    public void saveColorCommands(List<ColorCommand> commands) {
        String json = gson.toJson(commands);
        prefs.edit().putString(KEY_COLOR_COMMANDS, json).apply();
    }

    /**
     * 获取颜色指令列表
     * 如果没有保存过，返回默认配置
     */
    public List<ColorCommand> getColorCommands() {
        String json = prefs.getString(KEY_COLOR_COMMANDS, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<ColorCommand>>(){}.getType();
            return gson.fromJson(json, type);
        }
        return getDefaultColorCommands();
    }

    /**
     * 获取默认的颜色指令配置
     */
    private List<ColorCommand> getDefaultColorCommands() {
        List<ColorCommand> commands = new ArrayList<>();
        commands.add(new ColorCommand(0xFFE74C3C, "红色", "请完成5个俯卧撑💪"));
        commands.add(new ColorCommand(0xFFE67E22, "橙色", "请大声朗读一首诗📖"));
        commands.add(new ColorCommand(0xFFF39C12, "黄色", "请说出三个成语📝"));
        commands.add(new ColorCommand(0xFF27AE60, "绿色", "请做10次深蹲🏃"));
        commands.add(new ColorCommand(0xFF3498DB, "蓝色", "请唱一首歌🎵"));
        commands.add(new ColorCommand(0xFF9B59B6, "紫色", "请讲一个笑话😄"));
        commands.add(new ColorCommand(0xFFFD79A8, "粉色", "请跳10次🤸"));
        commands.add(new ColorCommand(0xFF00CEC9, "青色", "请说出5种水果🍎"));
        return commands;
    }
}