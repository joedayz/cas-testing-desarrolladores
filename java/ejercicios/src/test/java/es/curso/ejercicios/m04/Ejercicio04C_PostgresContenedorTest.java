package es.curso.ejercicios.m04;

import es.curso.tienda.TiendaApplication;
import es.curso.tienda.dominio.PedidoRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

/**
 * EJERCICIO 04-C (intermedio) - La misma persistencia contra PostgreSQL real, en un contenedor (Podman o Docker).
 *
 * Por que: H2 no es PostgreSQL. Tipos, SQL especifico, secuencias y bloqueos pueden comportarse distinto.
 * Si en produccion usas PostgreSQL, pruebalo con PostgreSQL.
 *
 * Requisitos: motor de contenedores accesible (docs/contenedores-podman.md).
 *   - Verifica antes:   podman run --rm hello-world     (o docker run --rm hello-world)
 *   - Ejecuta con:      mvn -pl ejercicios test -Dexcluded.groups=ui -Dtest=Ejercicio04C*
 *
 * Tareas:
 *  1. Anade a esta clase un contenedor PostgreSQL:
 *        @Container @ServiceConnection static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
 *     y las anotaciones @Testcontainers y @AutoConfigureTestDatabase(replace = NONE).
 *  2. Copia aqui las pruebas del ejercicio 04-A (o hereda de una clase base comun) y comprueba que pasan en ambos motores.
 *  3. Anota: cuanto tarda la primera ejecucion y las siguientes? Por que? (descarga de imagen, arranque del contenedor)
 *  4. Anade una prueba que solo tenga sentido en PostgreSQL (por ejemplo, comprobar la version con SELECT version()).
 *
 * Si tu maquina no puede ejecutar contenedores, deja este ejercicio y haz el 04-A: es el respaldo con H2.
 */
@Disabled("Ejercicio 04-C: quita esta anotacion cuando empieces")
@Tag("contenedores")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = TiendaApplication.class)
class Ejercicio04C_PostgresContenedorTest {

    @Autowired PedidoRepository repositorio;

    // TODO: contenedor PostgreSQL con @Container y @ServiceConnection

    @Test
    void contratoDePersistenciaEnPostgres() {
        // TODO
    }
}
