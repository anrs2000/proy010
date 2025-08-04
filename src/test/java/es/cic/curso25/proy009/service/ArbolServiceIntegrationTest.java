package es.cic.curso25.proy009.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import es.cic.curso25.proy009.exceptiones.NotFoundException;
import es.cic.curso25.proy009.model.Arbol;
import es.cic.curso25.proy009.model.Rama;
import es.cic.curso25.proy009.repository.ArbolRepository;

@ActiveProfiles("test")
@SpringBootTest
public class ArbolServiceIntegrationTest {

    @Autowired
    private ArbolService arbolService;

    @Autowired
    private ArbolRepository arbolRepository;

    Arbol arbol;
    Arbol arbolCreado;
    Rama rama;
    Rama ramaCreada;

    @BeforeEach
    void preparacion(){
        arbolRepository.deleteAll();
        arbol = new Arbol();
        arbol.setAltura(12.0);
        arbol.setCaducifolio(false);

        rama = new Rama();
        rama.setColorHojas("verde");
        rama.setFormaHojas("pentágono");
        rama.setPodrida(false);
        // rama.setVersion(1L);

        // arbol.addRama(rama);

        arbolCreado = arbolService.create(arbol);

        //Actualizamos el árbo, de forma que lo guardamos incluyendo la rama que le acabamos de agregar
        arbolCreado = arbolService.createRama(arbolCreado.getId(), rama);

        // ramaCreada = new Rama();
        ramaCreada = arbolCreado.getRamas().stream()
        .filter(r->rama.getColorHojas().equals(r.getColorHojas()) && rama.getFormaHojas().equals(r.getFormaHojas()) && rama.isPodrida() == (r.isPodrida()))
        .findFirst().get();

        // arbolService.createRama(arbolCreado.getId(), ramaCreada.get());
    }

    @Test
    void testCreate() {
        assertTrue(arbolCreado.getId() > 0);

        //Comprobamos que al buscar el arbol que hemos guardado en la BD no lanza ninguna execepcion (como una NotFound)
        assertDoesNotThrow(() -> arbolService.get(arbolCreado.getId()));

        Arbol arbolEnBd = arbolService.get(arbolCreado.getId());        
        assertEquals(arbol.getAltura(), arbolEnBd.getAltura());
    }

    @Test
    void testCreateRama(){
        // arbolService.createRama(arbolCreado.getId(), ramaCreada);
        assertTrue(ramaCreada.getId() > 0);
        //Comprobamos que al buscar la rama que hemos guardado en la BD no lanza ninguna execepcion (como una NotFound)
        assertDoesNotThrow(() -> arbolService.getRama(arbolCreado.getId(), ramaCreada.getId()));
    }

    @Test
    void testGet() {
        Arbol arbolObtenido = arbolService.get(arbolCreado.getId());

        assertEquals(arbolCreado.getId(), arbolObtenido.getId());
        assertEquals(arbolCreado.getAltura(), arbolObtenido.getAltura());
    }

    @Test
    void testGetArbolNoExistente() {
        assertThrows(NotFoundException.class, () -> {
            arbolService.get(234729374238L);
        });
    }

    @Test
    void testGetRama(){
        Rama ramaEncontrada = arbolService.getRama(arbolCreado.getId(), ramaCreada.getId());
        assertEquals(ramaEncontrada.getColorHojas(), ramaCreada.getColorHojas());
        assertEquals(ramaEncontrada.getFormaHojas(), ramaCreada.getFormaHojas());
        assertEquals(ramaEncontrada.isPodrida(), ramaCreada.isPodrida());
    }

    @Test
    void testGetAll() {
        Arbol arbol2 = new Arbol();
        arbol2.setAltura(20.0);
        arbol2.setCaducifolio(false);
        arbolService.create(arbol2);

        List<Arbol> arboles = arbolService.getAll();

        assertEquals(2, arboles.size());
        assertTrue(arboles.stream().anyMatch(a -> a.getAltura() == 12.0));
        assertTrue(arboles.stream().anyMatch(a -> a.getAltura() == 20.0));
    }

    @Test
    void testUpdate() {
        arbolCreado.setAltura(25.0);
        arbolService.update(arbolCreado.getId(), arbolCreado);

        Arbol arbolActualizado = arbolService.get(arbolCreado.getId());

        assertEquals(25.0, arbolActualizado.getAltura());
    }

    @Test
    void testUpdateRama(){
        rama.setColorHojas("Azul");
        rama.setFormaHojas("Puntiagudas");
        rama.setPodrida(true);

        arbolService.updateRama(ramaCreada.getId(), arbolCreado.getId(), rama);


        Rama ramaEncontrada = arbolService.getRama(ramaCreada.getId(), arbolCreado.getId());
        
        assertEquals(ramaEncontrada.getColorHojas(), rama.getColorHojas());
        assertEquals(ramaEncontrada.getFormaHojas(), rama.getFormaHojas());
        assertEquals(ramaEncontrada.isPodrida(), rama.isPodrida());
    }

    @Test
    void testDelete() {
        Long idArbol = arbolCreado.getId();
        arbolService.delete(idArbol);
        assertThrows(NotFoundException.class, () -> arbolService.get(idArbol));
    }

    @Test
    void testDeleteRama() {
        arbolService.deleteRama(ramaCreada.getId(), arbolCreado.getId());

        // La rama ya no debe existir
        assertThrows(NotFoundException.class, () -> {
            arbolService.getRama(arbolCreado.getId(), ramaCreada.getId());
        });
    }
}
