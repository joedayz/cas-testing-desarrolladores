package es.curso.ejercicios.m07.cucumber;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Ejercicio 07-I (Cucumber). Enunciado en modulos/07-testing-funcional-selenium/ejercicios.md.
 *
 * No corre con "mvn test" (esta excluida en el pom): se ejecuta pidiendola por nombre.
 * Ejecuta:  mvn -pl ejercicios test -Dtest=Ejercicio07I_CucumberTest
 * Informe:  ejercicios/target/cucumber/informe.html
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "es.curso.ejercicios.m07.cucumber")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/cucumber/informe.html")
public class Ejercicio07I_CucumberTest {
}
