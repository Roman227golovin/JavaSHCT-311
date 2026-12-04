package analyzer.core.strategy;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;

public class StrategyScanner {

    public void scan(String packageName, StrategyRegistry registry) throws ClassNotFoundException {
        try (ScanResult result = new ClassGraph()
                .enableClasspath()
                .enableNonSystemModules()
                .enableClassInfo()
                .enableAnnotationInfo()
                .scan()) {

            for (ClassInfo info : result.getClassesWithAnnotation(StrategyComponent.class.getName())) {
                Class<?> clazz = Class.forName(info.getName());

                StrategyComponent annotation = clazz.getAnnotation(StrategyComponent.class);
                registry.register(annotation.value(), clazz);
            }
        }
    }
}

