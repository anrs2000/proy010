package es.cic.curso25.proy009.service;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.cic.curso25.proy009.exceptiones.NotFoundException;
import es.cic.curso25.proy009.model.Arbol;
import es.cic.curso25.proy009.model.Rama;
import es.cic.curso25.proy009.repository.ArbolRepository;

@Service
@Transactional
public class ArbolService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ArbolService.class);

    @Autowired
    private ArbolRepository arbolRepository;

    @Transactional(readOnly = true)
    public Arbol get(Long id) {
        LOGGER.info(String.format("Obteniendo el árbol con id %d", id));
        Optional<Arbol> arbol = arbolRepository.findById(id);

        if (arbol.isEmpty()) {
            throw new NotFoundException(String.format("No se encuentra ningún arbol con el id %d", id));
        }
        return arbol.get();
    }

    @Transactional(readOnly = true)
    public List<Arbol> getAll() {
        LOGGER.info("Obteniendo todos los árboles de la BD");
        List<Arbol> arboles = arbolRepository.findAll();

        return arboles;
    }

    public Rama getRama(Long idArbol, Long idRama) {
        LOGGER.info(String.format("Obteniendo la rama %d del arbol con id %d", idRama, idArbol));
        Arbol arbol = this.get(idArbol);

        Optional<Rama> ramaEncontrada = Optional.empty();

        List<Rama> ramasDelArbol = arbol.getRamas();

        if (ramasDelArbol.size() > 0) {
            for (int i = 0; i < ramasDelArbol.size(); i++) {
                if (ramasDelArbol.get(i).getId().equals(idRama)) {
                    ramaEncontrada = Optional.ofNullable(ramasDelArbol.get(i));
                }
            }
        }

        if (ramaEncontrada.isEmpty()) {
            throw new NotFoundException(
                    String.format("No existe ninguna rama con id %d en el arbol %d", idRama, idArbol));
        }

        return ramaEncontrada.get();
    }

    public Arbol create(Arbol arbol) {
        LOGGER.info("Creando un nuevo árbol en la BD");
        return arbolRepository.save(arbol);
    }

    public Arbol createRama(Long idArbol, Rama rama) {
        LOGGER.info(String.format("Creando una nueva rama en el arol con id %d", idArbol));
        // Si no encuentra el árbol, el método get lanzará la excepción
        Arbol arbol = this.get(idArbol);

        arbol.addRama(rama);

        // Guardamos el arbol actualizado en la BD
        Arbol arbolGuardado = arbolRepository.save(arbol);

        // Inicializar colección ramas para evitar LazyInitializationException
        arbolGuardado.getRamas().size();

        return arbolGuardado;
    }

    public Arbol update(Long id, Arbol nuevoArbol) {
        LOGGER.info(String.format("Actualizando el árbol con id %d", id));
        // Comprobamos que el arbol existiera previamente en la BD (si no, lanzará una excepción)
        this.get(id);

        // Si existe:
        nuevoArbol.setId(id); //Damos al nuevo arbol el id del antiguo
        return arbolRepository.save(nuevoArbol); //Actualizamos con las características del nuevo
    }

    public Rama updateRama(Long idRama, Long idArbol, Rama ramaActualizada) {
        LOGGER.info(String.format("Actualizando la rama %d del árbol con id %d", idRama, idArbol));
        Arbol arbol = this.get(idArbol);

        // Comprobamos si la rama existe en el árbol, con el método getRama, que lanza
        // una NotFoundException en caso de no encontrarla
        this.getRama(idArbol, idRama);

        // En caso de existir, la actualizamos
        boolean encontrada = false;
        Iterator<Rama> iterator = arbol.getRamas().iterator();
        while (iterator.hasNext() && encontrada == false) {
            Rama rama = iterator.next();
            if (rama.getId().equals(idRama)) {
                ramaActualizada.setId(idRama);
                arbol.removeRama(rama);
                arbol.addRama(ramaActualizada);
                encontrada = true;
            }
        }

        return ramaActualizada;
    }

    public void delete(Long id) {
        LOGGER.info(String.format("Eliminando el árbol con id %d", id));
        arbolRepository.deleteById(id);
    }

    public Arbol deleteRama(Long idRama, Long idArbol) {
        LOGGER.info(String.format("Eliminando la rama %d del árbol con id %d", idRama, idArbol));
        Arbol arbol = this.get(idArbol);

        // Comprobamos si la rama existe en el árbol, con el método getRama, que lanza
        // una NotFoundException en caso de no encontrarla
        this.getRama(idArbol, idRama);

        // En caso de existir, la borramos
        boolean encontrada = false;
        Iterator<Rama> iterator = arbol.getRamas().iterator();
        while (iterator.hasNext() && encontrada == false) {
            Rama rama = iterator.next();
            if (rama.getId().equals(idRama)) {
                arbol.removeRama(rama);
                encontrada = true;
            }
        }
        return arbol;
    }

}
