package wbs.utils.util.configuration.serialization;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@ConfigDefinition
public @interface ConfigSerialize {
    /// An override key to be used instead of the field name itself. If blank,
    /// the field name will be converted from lowerCamelCase to hyphen-snake-case
    String key() default "";
    /// When the field is marked as required, it must be present in the config, else an
    /// error will be thrown
    boolean isRequired() default false;
    String[] description() default {};
}
