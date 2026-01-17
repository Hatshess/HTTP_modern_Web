package ru.netology;

import java.util.HashMap;
import java.util.Map;

public class Headers {
    private final Map<String, String> map = new HashMap<>();

    public void add(String key, String value) {
        map.put(key.toLowerCase(), value);
    }

    public String get(String key) {
        return map.get(key.toLowerCase());
    }

    // Новый метод: возвращает значение или дефолтное, если ключа нет
    public String getOrDefault(String key, String defaultValue) {
        String value = get(key);
        return (value != null) ? value : defaultValue;
    }
}


