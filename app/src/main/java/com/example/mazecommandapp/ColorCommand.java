package com.example.mazecommandapp;

/**
 * 颜色指令数据模型
 * 用于存储彩色方块的颜色和对应的指令文本
 */
public class ColorCommand {
    private int color;           // ARGB格式的颜色值
    private String colorName;    // 颜色名称（如"红色"）
    private String command;      // 指令文本

    public ColorCommand(int color, String colorName, String command) {
        this.color = color;
        this.colorName = colorName;
        this.command = command;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public String getColorName() {
        return colorName;
    }

    public void setColorName(String colorName) {
        this.colorName = colorName;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }
}