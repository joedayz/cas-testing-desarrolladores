package es.curso.ejercicios.m07.cucumber;

import es.curso.tienda.TiendaApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

/** Arranca la Tienda completa en un puerto aleatorio, una sola vez para todos los escenarios. */
@CucumberContextConfiguration
@SpringBootTest(classes = TiendaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConfiguracionCucumber {
}
