# 迷宫指令 APP

## 项目概述
这是一个交互式迷宫游戏应用，用户可以在迷宫中移动，触发彩色方块显示自定义指令。

## 功能特性
- 🎮 可自定义尺寸的迷宫生成（N×N）
- 🎨 彩色方块系统（可设置彩色方块占比）
- ⚙️ 自定义指令设置界面
- 📱 现代化Material Design UI设计
- 💾 本地数据持久化存储

## 技术规格
- **编译SDK版本**: 34
- **最小SDK版本**: 21
- **目标SDK版本**: 34
- **Gradle版本**: 8.10.2
- **AGP版本**: 8.7.3
- **编程语言**: Java

## 项目结构
```
MazeCommandApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/mazecommand/
│   │       │   ├── MainActivity.java          # 主界面（迷宫游戏）
│   │       │   ├── SettingsActivity.java      # 设置界面
│   │       │   ├── MazeView.java              # 迷宫视图组件
│   │       │   ├── ColorCommand.java          # 颜色指令数据模型
│   │       │   ├── ColorCommandAdapter.java   # 设置列表适配器
│   │       │   └── PreferencesHelper.java     # 数据存储助手
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml      # 主界面布局
│   │       │   │   ├── activity_settings.xml  # 设置界面布局
│   │       │   │   ├── dialog_command.xml     # 指令对话框布局
│   │       │   │   ├── dialog_maze_config.xml # 迷宫配置对话框
│   │       │   │   └── item_color_command.xml # 颜色指令列表项
│   │       │   ├── values/
│   │       │   │   ├── colors.xml             # 颜色资源
│   │       │   │   ├── strings.xml            # 字符串资源
│   │       │   │   └── themes.xml             # 主题样式
│   │       │   └── drawable/                  # 图标资源
│   │       └── AndroidManifest.xml            # 应用清单
│   └── build.gradle                           # 应用级构建配置
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties          # Gradle包装器配置
├── build.gradle                               # 项目级构建配置
└── settings.gradle                            # 项目设置
```

## 使用说明

### 主界面功能
1. **开始游戏**: 点击"开始新游戏"配置迷宫参数
2. **方向控制**: 使用屏幕上的上下左右按钮移动
3. **触发指令**: 经过彩色方块会弹出指令对话框
4. **完成目标**: 到达迷宫终点完成游戏

### 设置界面
1. 点击主界面的"设置"按钮进入
2. 为每种颜色自定义指令文本
3. 设置会自动保存

## 安装步骤
1. 在Android Studio中打开项目
2. 等待Gradle同步完成
3. 连接设备或启动模拟器
4. 点击"Run"按钮安装运行

## 开发环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17 或更高版本
- Android SDK 34

## 许可证
本项目仅供学习参考使用。