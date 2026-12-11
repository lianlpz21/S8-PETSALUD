package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Administración de productos disponibles para la venta")
@SecurityRequirement(name = "basicAuth")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Agregar un producto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto agregado"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        return ResponseEntity.ok(toModel(productoService.agregarProducto(producto)));
    }

    @Operation(summary = "Obtener un producto por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto encontrado"), @ApiResponse(responseCode = "404", description = "Producto no encontrado")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id).map(p -> ResponseEntity.ok(toModel(p))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un producto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto actualizado"), @ApiResponse(responseCode = "404", description = "Producto no encontrado")})
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        return ResponseEntity.ok(toModel(productoService.actualizarProducto(id, producto)));
    }

    @Operation(summary = "Eliminar un producto")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Producto eliminado")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar todos los productos")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        return ResponseEntity.ok(toCollection(productoService.listarProductos()));
    }

    @Operation(summary = "Listar productos por categoría")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(@RequestParam String categoria) {
        return ResponseEntity.ok(toCollection(productoService.listarProductosPorCategoria(categoria)));
    }

    @Operation(summary = "Listar productos con stock bajo")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(@RequestParam Integer cantidad) {
        return ResponseEntity.ok(toCollection(productoService.listarProductosConStockBajo(cantidad)));
    }

    private EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
    }

    private CollectionModel<EntityModel<Producto>> toCollection(List<Producto> productos) {
        List<EntityModel<Producto>> modelos = productos.stream().map(this::toModel).toList();
        return CollectionModel.of(modelos, linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
    }
}
