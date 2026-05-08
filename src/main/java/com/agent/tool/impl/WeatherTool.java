package com.agent.tool.impl;

import com.agent.tool.Tool;
import com.agent.tool.ToolResult;

import java.util.Map;

public class WeatherTool {

    private static final Map<String, String> WEATHER_DB = Map.of(
            "北京", "晴，温度 35°C，湿度 40%，风力 2级",
            "上海", "多云，温度 28°C，湿度 65%，风力 3级",
            "深圳", "雷阵雨，温度 30°C，湿度 80%，风力 4级",
            "杭州", "阴转晴，温度 22°C，湿度 55%，风力 2级",
            "成都", "小雨，温度 18°C，湿度 75%，风力 1级"
    );

    @Tool(name = "get_weather", description = "查询指定城市的天气，参数: city(城市名称)")
    public ToolResult getWeather(String city) {
        String weather = WEATHER_DB.getOrDefault(city, "晴转多云，温度 25°C，湿度 50%，风力 2级");
        return ToolResult.success(city + "天气: " + weather);
    }
}
