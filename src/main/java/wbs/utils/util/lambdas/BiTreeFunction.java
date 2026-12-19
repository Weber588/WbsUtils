package wbs.utils.util.lambdas;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

public class BiTreeFunction<T extends @Nullable Object, U, R> implements BiFunction<T, U, R> {
    private final Map<T, BiFunction<T, U, R>> comparisonTree;
    private final BiFunction<T, U, R> defaultFunction;

    public BiTreeFunction(Map<T, BiFunction<T, U, R>> comparisonTree, BiFunction<T, U, R> defaultFunction) {
        this.comparisonTree = comparisonTree;
        this.defaultFunction = defaultFunction;
    }

    @UnknownNullability
    @Override
    public R apply(T t, U u) {
        return comparisonTree.keySet()
                .stream()
                .filter(obj -> Objects.equals(t, obj))
                .map(comparisonTree::get)
                .findFirst()
                .orElse(defaultFunction)
                .apply(t, u);
    }
}
