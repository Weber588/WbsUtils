package wbs.utils.util.lambdas;

import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class TreeFunction<T extends @Nullable Object, R> implements Function<T, R> {
    private final Map<T, Function<T, R>> comparisonTree;
    private final Function<T, R> defaultFunction;

    public TreeFunction(Map<T, Function<T, R>> comparisonTree, Function<T, R> defaultFunction) {
        this.comparisonTree = comparisonTree;
        this.defaultFunction = defaultFunction;
    }

    @UnknownNullability
    @Override
    public R apply(T t) {
        return comparisonTree.keySet()
                .stream()
                .filter(obj -> Objects.equals(t, obj))
                .map(comparisonTree::get)
                .findFirst()
                .orElse(defaultFunction)
                .apply(t);
    }
}
