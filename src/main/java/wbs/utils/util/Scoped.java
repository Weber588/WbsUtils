package wbs.utils.util;

public interface Scoped<C extends Scoped<C>> {
    default C getThis() {
        //noinspection unchecked
        return (C) this;
    }
}
