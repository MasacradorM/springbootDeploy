package com.api.productos;

import com.api.productos.model.Producto;
import com.api.productos.repository.ProductoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductoRepository repository;

    private static Long productoId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    // ─── TEST 1: Crear producto ───────────────────────────────
    @Test
    @Order(1)
    @DisplayName("POST /api/productos → debe crear un producto y retornar 201")
    void testCrearProducto() throws Exception {
        Producto nuevo = Producto.builder()
                .nombre("Laptop Dell")
                .descripcion("Laptop para desarrolladores")
                .precio(new BigDecimal("1299.99"))
                .stock(10)
                .build();

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Laptop Dell"))
                .andExpect(jsonPath("$.precio").value(1299.99));
    }

    // ─── TEST 2: Listar productos ─────────────────────────────
    @Test
    @Order(2)
    @DisplayName("GET /api/productos → debe retornar lista de productos")
    void testListarProductos() throws Exception {
        // Insertar datos de prueba
        repository.save(Producto.builder()
                .nombre("Mouse Logitech")
                .precio(new BigDecimal("29.99"))
                .stock(50)
                .build());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].nombre").value("Mouse Logitech"));
    }

    // ─── TEST 3: Obtener por ID ───────────────────────────────
    @Test
    @Order(3)
    @DisplayName("GET /api/productos/{id} → debe retornar el producto correcto")
    void testObtenerPorId() throws Exception {
        Producto guardado = repository.save(Producto.builder()
                .nombre("Teclado Mecánico")
                .precio(new BigDecimal("89.99"))
                .stock(20)
                .build());

        mockMvc.perform(get("/api/productos/" + guardado.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Teclado Mecánico"));
    }

    // ─── TEST 4: Actualizar producto ──────────────────────────
    @Test
    @Order(4)
    @DisplayName("PUT /api/productos/{id} → debe actualizar el producto")
    void testActualizarProducto() throws Exception {
        Producto guardado = repository.save(Producto.builder()
                .nombre("Monitor 24\"")
                .precio(new BigDecimal("199.99"))
                .stock(5)
                .build());

        Producto actualizado = Producto.builder()
                .nombre("Monitor 27\"")
                .descripcion("Monitor 4K actualizado")
                .precio(new BigDecimal("299.99"))
                .stock(8)
                .build();

        mockMvc.perform(put("/api/productos/" + guardado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Monitor 27\""))
                .andExpect(jsonPath("$.precio").value(299.99));
    }

    // ─── TEST 5: Eliminar producto ────────────────────────────
    @Test
    @Order(5)
    @DisplayName("DELETE /api/productos/{id} → debe eliminar y retornar 204")
    void testEliminarProducto() throws Exception {
        Producto guardado = repository.save(Producto.builder()
                .nombre("Webcam HD")
                .precio(new BigDecimal("49.99"))
                .stock(15)
                .build());

        mockMvc.perform(delete("/api/productos/" + guardado.getId()))
                .andExpect(status().isNoContent());

        // Verificar que ya no existe
        mockMvc.perform(get("/api/productos/" + guardado.getId()))
                .andExpect(status().isNotFound());
    }

    // ─── TEST 6: Validaciones ─────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("POST /api/productos → debe retornar 400 si datos inválidos")
    void testValidaciones() throws Exception {
        // Producto sin nombre ni precio
        Producto invalido = Producto.builder()
                .nombre("")
                .stock(-1)
                .build();

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").exists());
    }

    // ─── TEST 7: Buscar por nombre ────────────────────────────
    @Test
    @Order(7)
    @DisplayName("GET /api/productos/buscar?nombre=xxx → debe filtrar correctamente")
    void testBuscarPorNombre() throws Exception {
        repository.save(Producto.builder()
                .nombre("Auriculares Sony")
                .precio(new BigDecimal("79.99"))
                .stock(25)
                .build());

        mockMvc.perform(get("/api/productos/buscar?nombre=Sony"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value(containsString("Sony")));
    }
}
