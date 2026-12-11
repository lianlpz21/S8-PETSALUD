package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de ventas de productos")
@SecurityRequirement(name = "basicAuth")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Registrar una venta")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Venta registrada"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(@RequestParam Long usuarioId, @RequestBody List<Long> productosIds) {
        return ResponseEntity.ok(toModel(ventaService.realizarVenta(usuarioId, productosIds)));
    }

    @Operation(summary = "Obtener una venta por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Venta encontrada"), @ApiResponse(responseCode = "404", description = "Venta no encontrada")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id).map(v -> ResponseEntity.ok(toModel(v))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar ventas de un usuario")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(toCollection(ventaService.listarVentasPorUsuario(usuarioId)));
    }

    @Operation(summary = "Listar todas las ventas")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        return ResponseEntity.ok(toCollection(ventaService.listarTodasLasVentas()));
    }

    private EntityModel<Venta> toModel(Venta venta) {
        return EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
    }

    private CollectionModel<EntityModel<Venta>> toCollection(List<Venta> ventas) {
        List<EntityModel<Venta>> modelos = ventas.stream().map(this::toModel).toList();
        return CollectionModel.of(modelos, linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel());
    }
}
