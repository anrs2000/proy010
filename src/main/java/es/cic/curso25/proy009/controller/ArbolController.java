package es.cic.curso25.proy009.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.cic.curso25.proy009.exceptiones.ModificacionSecurityException;
import es.cic.curso25.proy009.model.Arbol;
import es.cic.curso25.proy009.model.Rama;
import es.cic.curso25.proy009.service.ArbolService;

@RestController
@RequestMapping("/api/arbol")
public class ArbolController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ArbolController.class);

    @Autowired
    private ArbolService arbolService;

    @GetMapping("/{id}")
    public Arbol get(@PathVariable Long id) {
        LOGGER.info(String.format("Obteniendo el arbol con id con la ruta /api/arbol/%d", id, id));
        Arbol arbol = arbolService.get(id);
        return arbol;

    }

    @GetMapping()
    public List<Arbol> getAll() {
        LOGGER.info("Obteniendo todos los árboles con la ruta /api/arbol");
        return arbolService.getAll();
    }

    @GetMapping("/{idArbol}/{idRama}")
    public Rama getRama(@PathVariable Long idArbol, @PathVariable Long idRama) {
        LOGGER.info(String.format("Obteniendo la rama %d del árbol %d con la ruta /api/arbol/%d/%d", idRama, idArbol,
                idArbol, idRama));
        return arbolService.getRama(idArbol, idRama);
    }

    @PostMapping("/guardar")
    public Arbol create(@RequestBody Arbol arbol) {
        LOGGER.info("Creando un nuevo arbol con la ruta /api/arbol/guardar");
        arbolService.create(arbol);
        return arbol;
    }

    @PostMapping("/{id}/rama")
    public Arbol createRama(@PathVariable Long id, @RequestBody Rama rama) {
        LOGGER.info(String.format("Creando una nueva rama en el arbol %d con la ruta /api/arbol/id/rama", id));
        return arbolService.createRama(id, rama);
    }

    @PutMapping("/{id}")
    public Arbol update(@PathVariable Long id, @RequestBody Arbol arbol) {
        LOGGER.info(String.format("Actualizando el arbol %d con la ruta / api/arbol/%d", id, id));
        return arbolService.update(id, arbol);
    }

    @PutMapping("/{idArbol}/{idRama}")
    public Rama updateRama(@PathVariable Long idRama, @PathVariable Long idArbol, @RequestBody Rama ramaActualizada) {
        LOGGER.info(String.format("Actualizando la rama %d del arbol %d con la ruta /api/arbol/%d/%d", idRama, idArbol,
                idArbol, idRama));
        return arbolService.updateRama(idRama, idArbol, ramaActualizada);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        LOGGER.info(String.format("ELiminando el arbol %d con la ruta /api/arbol/%d", id, id));
        arbolService.delete(id);
    }

    @DeleteMapping("/{idArbol}/{idRama}")
    public Arbol deleteRama(@PathVariable Long idRama, @PathVariable Long idArbol) {
        LOGGER.info(String.format("Eliminando la rama %d desde la ruta /api/arbol/%d/%d", idRama, idArbol, idArbol,
                idRama));

        return arbolService.deleteRama(idRama, idArbol);
    }

}
