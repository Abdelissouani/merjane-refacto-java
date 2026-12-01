package com.nimbleways.springboilerplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Guards the separation of layers: controllers -> services -> repositories, with a framework-free domain. */
@AnalyzeClasses(packages = "com.nimbleways.springboilerplate", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule LAYERS_ARE_ONLY_ACCESSED_FROM_ABOVE = layeredArchitecture()
            .layer("Controllers").definedBy("..controllers..")
            .layer("Services").definedBy("..services..")
            .layer("Repositories").definedBy("..repositories..")
            .whereLayer("Controllers").mayNotBeAccessedByAnyLayer()
            .whereLayer("Services").mayOnlyBeAccessedByLayers("Controllers")
            .whereLayer("Repositories").mayOnlyBeAccessedByLayers("Services");

    @ArchTest
    static final ArchRule CONTROLLERS_DO_NOT_MANIPULATE_ENTITIES = noClasses()
            .that().resideInAPackage("..controllers..")
            .should().dependOnClassesThat().resideInAPackage("..entities..");

    @ArchTest
    static final ArchRule DOMAIN_DOES_NOT_DEPEND_ON_OUTER_LAYERS = noClasses()
            .that().resideInAPackage("..entities..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..controllers..", "..services..", "..repositories..", "..dto..");
}
