package analyzer.core.strategy;

import java.util.HashMap;
import java.util.Map;

public class StrategyRegistry {
    private final Map<String, Class<?>> strategies = new HashMap<>();

    public void register(String name, Class<?> clazz) {
        if (strategies.containsKey(name)) {
            throw new IllegalArgumentException("Стратегия уже существует: " + name);
        }
        strategies.put(name, clazz);
    }

    public <T> T create(String name, Class<?> type) {
        Class<?> clazz = strategies.get(name);

        if (clazz == null) {
            throw new IllegalArgumentException("Стратегия не найдена: " + name);
        }

        if (!type.isAssignableFrom(clazz)) {
            throw new IllegalArgumentException("Неверный тип стратегии: " + name);
        }

        try {
            return (T) type.cast(clazz.getDeclaredConstructor().newInstance());
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Не удалось создать стратегию", e);
        }
    }
}
