package com.orderup;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The business rules of every module are plain Java (ADR 0002). It only reads the compiled classes. */
class PlainCoreTest {

    private static final ArchRule CORE_IS_PLAIN_JAVA = noClasses()
            .that().resideInAPackage("..core..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "org.hibernate..", "..adapters..");

    @Test
    void theCoreDoesNotUseSpringJpaOrAdapters() {
        JavaClasses ourClasses = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.orderup");

        CORE_IS_PLAIN_JAVA.check(ourClasses);
    }

    @ParameterizedTest
    @ValueSource(strings = {"UsesSpring", "UsesJpa", "UsesAnAdapter"})
    void theRuleNoticesABrokenCore(String brokenClass) {
        JavaClasses brokenCore = new ClassFileImporter().importPackages("fixtures.brokencore");

        assertThatThrownBy(() -> CORE_IS_PLAIN_JAVA.check(brokenCore))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining(brokenClass);
    }
}
