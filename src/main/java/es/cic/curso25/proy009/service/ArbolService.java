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

    // Logger para registrar información y errores
    private static final Logger LOGGER = LoggerFactory.getLogger(ArbolService.class);

    // Inyección del repositorio de árboles
    @Autowired
    private ArbolRepository arbolRepository;

    /**
     * Obtiene un árbol por su id.
     * Lanza NotFoundException si no existe.
     */
    @Transactional(readOnly = true)
    public Arbol get(Long id) {
        LOGGER.info(String.format("Obteniendo el árbol con id %d", id));
        Optional<Arbol> arbol = arbolRepository.findById(id);

        if (arbol.isEmpty()) {
            throw new NotFoundException(String.format("No se encuentra ningún arbol con el id %d", id));
        }
        return arbol.get();
    }

    /**
     * Obtiene todos los árboles de la base de datos.
     */
    @Transactional(readOnly = true)
    public List<Arbol> getAll() {
        LOGGER.info("Obteniendo todos los árboles de la BD");
        List<Arbol> arboles = arbolRepository.findAll();

        return arboles;
    }

    /**
     * Obtiene una rama específica de un árbol por sus ids.
     * Lanza NotFoundException si no existe.
     */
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

    /**
     * Crea un nuevo árbol en la base de datos.
     */
    public Arbol create(Arbol arbol) {
        LOGGER.info("Creando un nuevo árbol en la BD");
        return arbolRepository.save(arbol);
    }

    /**
     * Añade una nueva rama a un árbol existente.
     * Devuelve el árbol actualizado.
     */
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

    /**
     * Actualiza los datos de un árbol existente.
     * Devuelve el árbol actualizado.
     */
    public Arbol update(Long id, Arbol nuevoArbol) {
        LOGGER.info(String.format("Actualizando el árbol con id %d", id));
        // Comprobamos que el arbol existiera previamente en la BD (si no, lanzará una excepción)
        Arbol arbolExistente = this.get(id);

        // Si existe, actualizamos las características:
        arbolExistente.setAltura(nuevoArbol.getAltura());
        arbolExistente.setCaducifolio(nuevoArbol.isCaducifolio());
        arbolExistente.setRamas(nuevoArbol.getRamas());

        return arbolRepository.save(arbolExistente);
    }

    /**
     * Actualiza los datos de una rama específica de un árbol.
     * Devuelve la rama actualizada.
     */
    public Rama updateRama(Long idRama, Long idArbol, Rama ramaActualizada) {
        LOGGER.info(String.format("Actualizando la rama %d del árbol con id %d", idRama, idArbol));
        Arbol arbol = this.get(idArbol);

        // Obtenemos la rama gestionada dentro del árbol (o lanzamos excepción si no existe)
        Rama ramaExistente = this.getRama(idArbol, idRama);

        // Actualizamos solo los campos que queremos modificar
        ramaExistente.setColorHojas(ramaActualizada.getColorHojas());
        ramaExistente.setFormaHojas(ramaActualizada.getFormaHojas());
        ramaExistente.setPodrida(ramaActualizada.isPodrida());

        // Guardamos el árbol, cascada actualizará la rama
        arbolRepository.save(arbol);

        return ramaExistente;
    }

    /**
     * Elimina un árbol por su id.
     */
    public void delete(Long id) {
        LOGGER.info(String.format("Eliminando el árbol con id %d", id));
        arbolRepository.deleteById(id);
    }

    /**
     * Elimina una rama específica de un árbol.
     * Devuelve el árbol actualizado.
     */
    public Arbol deleteRama(Long idRama, Long idArbol) {
        LOGGER.info(String.format("Eliminando la rama %d del árbol con id %d", idRama, idArbol));
        Arbol arbol = this.get(idArbol);

        // Comprobamos si la rama existe en el árbol, con el método getRama, que lanza una NotFoundException en caso de no encontrarla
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
