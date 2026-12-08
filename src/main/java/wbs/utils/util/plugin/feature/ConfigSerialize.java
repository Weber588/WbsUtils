package wbs.utils.util.plugin.feature;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigSerialize {
    String key() default "";
    boolean isRequired() default false;
    String[] description() default {};
    float min() default Float.MIN_VALUE;
    float max() default Float.MAX_VALUE;
    float step() default -1f;
    String[] allowedValues() default {};
}
