package es.curso.ejercicios.m05;

import es.curso.tienda.TiendaApplication;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Base de las pruebas de API: arranca la aplicacion completa en un puerto aleatorio (pasarela simulada).
 * La base de datos es compartida entre pruebas: cada prueba crea SUS datos y no asume los de otra.
 */
@SpringBootTest(classes = TiendaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class ApiBase {

    @LocalServerPort int puerto;
    TiendaApi api;

    @BeforeEach
    void iniciarCliente() {
        api = new TiendaApi(puerto);
    }
}
