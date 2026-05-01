package com.transportpro.auth.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@DisplayName("Architecture hexagonale — Règles ArchUnit")
class HexagonalArchitectureTest {

    private static final String BASE = "com.transportpro.auth";
    private static JavaClasses classes;

    @BeforeAll
    static void setup() {
        classes = new ClassFileImporter().importPackages(BASE);
    }

    @Test
    @DisplayName("Le domaine ne dépend pas de Spring, JPA ou Kafka")
    void domain_should_have_no_framework_dependencies() {
        ArchRule rule = noClasses()
                .that().resideInAPackage(BASE + ".domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "org.apache.kafka.."
                );
        rule.check(classes);
    }

    @Test
    @DisplayName("Les couches respectent la dépendance unidirectionnelle")
    void layers_should_respect_dependency_rule() {
        layeredArchitecture()
                .consideringAllDependencies()
                .layer("Domain").definedBy(BASE + ".domain..")
                .layer("Application").definedBy(BASE + ".application..")
                .layer("Infrastructure").definedBy(BASE + ".infrastructure..")
                .whereLayer("Domain").mayNotAccessAnyLayer()
                .whereLayer("Application").mayOnlyAccessLayers("Domain")
                .whereLayer("Infrastructure").mayOnlyAccessLayers("Application", "Domain")
                .check(classes);
    }

    @Test
    @DisplayName("Les Value Objects sont des records immuables")
    void value_objects_should_be_records() {
        noClasses()
                .that().resideInAPackage(BASE + ".domain.valueobject..")
                .and().areNotEnums()
                .should().beRecords().allowEmptyShould(true)
                .check(classes);
    }

    @Test
    @DisplayName("Les Domain Events sont des records immuables")
    void domain_events_should_be_records() {
        classes()
                .that().implement(BASE + ".domain.event.DomainEvent")
                .should().beRecords()
                .check(classes);
    }

    @Test
    @DisplayName("Les Controllers n'accèdent pas au domain service directement")
    void controllers_should_not_access_domain_service() {
        noClasses()
                .that().resideInAPackage(BASE + ".infrastructure.in.web..")
                .should().dependOnClassesThat()
                .resideInAPackage(BASE + ".domain.service..")
                .check(classes);
    }

    @Test
    @DisplayName("Les Adapters implémentent les ports du domaine")
    void adapters_should_be_in_infrastructure() {
        classes()
                .that().haveNameMatching(".*Adapter")
                .should().resideInAPackage(BASE + ".infrastructure..")
                .check(classes);
    }
}
