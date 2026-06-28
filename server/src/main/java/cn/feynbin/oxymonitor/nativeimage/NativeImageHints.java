package cn.feynbin.oxymonitor.nativeimage;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.aot.hint.TypeReference;

/**
 * GraalVM native image hints to ensure classes loaded via {@code spring.factories}
 * at runtime are included in the native image. Without these hints, GraalVM's
 * tree-shaking removes classes that are only referenced by string in
 * {@code META-INF/spring.factories} and loaded via {@code Class.forName()}.
 */
public class NativeImageHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        // Register the ApplicationContextInitializer classes listed in
        // spring-boot-autoconfigure's META-INF/spring.factories
        // These are loaded at runtime via Class.forName() from SpringFactoriesLoader
        hints.reflection()
            .registerType(
                TypeReference.of("org.springframework.boot.autoconfigure.SharedMetadataReaderFactoryContextInitializer"),
                MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS
            )
            .registerType(
                TypeReference.of("org.springframework.boot.autoconfigure.logging.ConditionEvaluationReportLoggingListener"),
                MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS
            );

        // Ensure the spring.factories resource itself is included
        hints.resources()
            .registerPattern("META-INF/spring.factories");
    }
}
