package es.cic.curso25.proy009.controller;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.cic.curso25.proy009.model.Arbol;
import es.cic.curso25.proy009.model.Rama;
import es.cic.curso25.proy009.repository.ArbolRepository;
import es.cic.curso25.proy009.repository.RamaRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
public class ArbolControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ArbolRepository arbolRepository;

    List<Rama> ramas = new ArrayList<>();
    Arbol arbol;
    String arbolJson;
    Arbol arbolCreado;
    Rama rama;
    Rama ramaCreada;

    @BeforeEach
    void preparacion() throws Exception {
        arbolRepository.deleteAll();

        arbol = new Arbol();
        arbol.setAltura(12.0);
        arbol.setCaducifolio(false);

        Rama rama = new Rama();
        rama.setColorHojas("Rojo");

        arbol.addRama(rama); // Esto asigna rama.setArbol(arbol) internamente

        arbolCreado = arbolRepository.save(arbol);

        arbolJson = objectMapper.writeValueAsString(arbolCreado);

        MvcResult resultado = mockMvc.perform(post("/api/arbol/guardar")
                .contentType("application/json")
                .content(arbolJson))
                .andExpect(status().isOk())
                .andReturn();

        arbolCreado = objectMapper.readValue(resultado.getResponse().getContentAsString(), Arbol.class);

        ramaCreada = arbolCreado.getRamas().get(0);
    }

    @Test
    void testCreate() throws Exception {
        mockMvc.perform(post("/api/arbol/guardar")
                .contentType("application/json")
                .content(arbolJson))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String respuesta = result.getResponse().getContentAsString();
                    Arbol arbolGuardado = objectMapper.readValue(respuesta, Arbol.class);
                    assertTrue(arbolGuardado.getId() > 0);
                    assertTrue(arbolGuardado.getAltura() == 12.0);

                    Optional<Arbol> arbolEnBd = arbolRepository.findById(arbolGuardado.getId());
                    assertTrue(arbolEnBd.get().equals(arbolGuardado));
                });
    }

    @Test
    void testCreateRama() throws Exception {
        Rama nuevaRama = new Rama();
        nuevaRama.setColorHojas("Verde");
        nuevaRama.setFormaHojas("Lanzada");
        String ramaJson = objectMapper.writeValueAsString(nuevaRama);

        MvcResult resultado = mockMvc.perform(post("/api/arbol/" + arbolCreado.getId() + "/rama")
                .contentType("application/json")
                .content(ramaJson))
                .andExpect(status().isOk())
                .andReturn();

        String respuesta = resultado.getResponse().getContentAsString();
        Arbol arbolActualizado = objectMapper.readValue(respuesta, Arbol.class);

        boolean existeRama = arbolActualizado.getRamas().stream()
                .anyMatch(r -> "Verde".equals(r.getColorHojas()) && "Lanzada".equals(r.getFormaHojas()));

        assertTrue(existeRama);
    }

    @Test
    void testGetAllArboles() throws Exception {
        Arbol arbol2 = new Arbol();
        arbol2.setAltura(20.0);
        arbol2.setCaducifolio(false);
        arbolRepository.save(arbol2);

        MvcResult result = mockMvc.perform(get("/api/arbol"))
                .andExpect(status().isOk())
                .andReturn();

        String respuesta = result.getResponse().getContentAsString();

        Arbol[] arbolesObtenidos = objectMapper.readValue(respuesta, Arbol[].class);

        assertTrue(arbolesObtenidos.length >= 2);
    }

    @Test
    void testGetArbolById() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/arbol/" + arbolCreado.getId()))
                .andExpect(status().isOk())
                .andReturn();

        String respuesta = result.getResponse().getContentAsString();
        Arbol arbolObtenido = objectMapper.readValue(respuesta, Arbol.class);

        assertEquals(arbolCreado.getId(), arbolObtenido.getId());
        assertEquals(arbolCreado.getAltura(), arbolObtenido.getAltura());
    }

    @Test
    void testGetArbolNoExistente() throws Exception{
        mockMvc.perform(get("/api/arbol/" + 2635238797439288L))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetRama() throws Exception {
        mockMvc.perform(get(String.format("/api/arbol/%d/%d", arbolCreado.getId(), ramaCreada.getId())))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String resultadoJSON = result.getResponse().getContentAsString();
                    System.out.println("Respuesta: " + resultadoJSON);
                    Rama ramaObtenida = objectMapper.readValue(resultadoJSON, Rama.class);

                    assertEquals(ramaObtenida.getId(), ramaCreada.getId());
                    assertEquals(ramaObtenida.getColorHojas(), ramaCreada.getColorHojas());
                    assertEquals(ramaObtenida.getFormaHojas(), ramaCreada.getFormaHojas());
                });
    }

    @Test
    void testUpdateArbol() throws Exception {
        arbolCreado.setAltura(25.0);
        String arbolJson = objectMapper.writeValueAsString(arbolCreado);

        mockMvc.perform(put("/api/arbol/" + arbolCreado.getId())
                .contentType("application/json")
                .content(arbolJson));
        // .andExpect(status().isOk());

        Optional<Arbol> arbolActualizado = arbolRepository.findById(arbolCreado.getId());
        assertTrue(arbolActualizado.isPresent());
        assertEquals(25.0, arbolActualizado.get().getAltura());
    }

    @Test
    void testUpdateArbolSinId() throws Exception{
        mockMvc.perform(put("/api/arbol/" + arbolCreado.getId())
                .contentType("application/json")
                .content(arbolJson));
    }

    @Test
    void testUpdateRama() throws Exception {
        // Modificamos atributos de la rama existente
        ramaCreada.setColorHojas("Morado");
        ramaCreada.setFormaHojas("Estrella");
        ramaCreada.setPodrida(true);

        String ramaJson = objectMapper.writeValueAsString(ramaCreada);

        MvcResult resultado = mockMvc
                .perform(put(String.format("/api/arbol/%d/%d", arbolCreado.getId(), ramaCreada.getId()))
                        .contentType("application/json")
                        .content(ramaJson))
                .andExpect(status().isOk())
                .andReturn();

        String respuesta = resultado.getResponse().getContentAsString();
        Rama ramaActualizada = objectMapper.readValue(respuesta, Rama.class);

        assertEquals("Morado", ramaActualizada.getColorHojas());
        assertEquals("Estrella", ramaActualizada.getFormaHojas());
        assertTrue(ramaActualizada.isPodrida());
    }

    @Test
    void testDeleteArbol() throws Exception {
        // arbol = arbolRepository.save(arbol);

        mockMvc.perform(delete("/api/arbol/" + arbolCreado.getId()))
                .andExpect(status().isOk());

        Optional<Arbol> arbolBorrado = arbolRepository.findById(arbolCreado.getId());
        assertFalse(arbolBorrado.isPresent());
    }

    @Test
    void testDeleteRama() throws Exception {
        MvcResult resultado = mockMvc
                .perform(delete(String.format("/api/arbol/%d/%d", arbolCreado.getId(), ramaCreada.getId())))
                .andExpect(status().isOk())
                .andReturn();

        String respuesta = resultado.getResponse().getContentAsString();
        Arbol arbolActualizado = objectMapper.readValue(respuesta, Arbol.class);

        boolean existeRama = arbolActualizado.getRamas().stream()
                .anyMatch(r -> r.getId().equals(ramaCreada.getId()));

        assertFalse(existeRama);
    }

}
