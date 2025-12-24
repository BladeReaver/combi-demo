package nl.romkema.combi_demo.backend;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.logging.Logger;

import static com.tngtech.archunit.lang.ConditionEvent.createMessage;
import static com.tngtech.archunit.lang.SimpleConditionEvent.violated;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

class ArchitectureTest {
    @Test
    public void some_architecture_rule() {
        JavaClasses importedClasses = new ClassFileImporter().importPackages("com.myapp");

        ArchRule rule = classes().that().areAnnotatedWith(Service.class)
                .or().haveNameMatching(".*Service")
                .should().resideInAPackage("..service..")
                .allowEmptyShould(true);

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Controller names should end with Controller")
    void testControllerNames() {
        ArchRule controllerNaming = classes()
                .that().areAnnotatedWith(Controller.class)
                .should().haveSimpleNameEndingWith("Controller");
    }

    @Test
    void testPackageIndependence() {
        ArchRule packageIndependence = classes().that().resideInAPackage("..service..")
//                .should(not(dependOnClassesThat(resideInAPackage("..model.."))));
                .should().onlyBeAccessed().byAnyPackage("..controller..");

    }

    @Test
    @DisplayName("All controllers should log")
    void testLogging() {
        ArchRule testLogging = methods()
                .that().areAnnotatedWith(Controller.class)
                .or().areAnnotatedWith(Service.class)
                .or().areAnnotatedWith(PostMapping.class)
                .or().areAnnotatedWith(GetMapping.class)
                .or().areAnnotatedWith(PutMapping.class)
                .should(log());
    }

    private static ArchCondition<? super JavaMethod> log() {
        return new ArchCondition<>("log") {
            @Override
            public void check(JavaMethod javaMethod, ConditionEvents events) {
                boolean logs = javaMethod.getMethodCallsFromSelf().stream()
                        .anyMatch(call -> call.getTargetOwner().isEquivalentTo(Logger.class));

                if (!logs) {
                    events.add(violated(javaMethod, createMessage(javaMethod, "does not log")));
                }
            }

        };
    }
}