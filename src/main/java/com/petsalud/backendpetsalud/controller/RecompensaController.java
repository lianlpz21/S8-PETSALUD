package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestión de puntos y recompensas de los clientes")
@SecurityRequirement(name = "basicAuth")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Operation(summary = "Agregar una recompensa a un usuario")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Recompensa agregada"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(@PathVariable Long usuarioId, @RequestBody Recompensa recompensa) {
        return ResponseEntity.ok(toModel(recompensaService.agregarRecompensa(usuarioId, recompensa)));
    }

    @Operation(summary = "Obtener una recompensa por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Recompensa encontrada"), @ApiResponse(responseCode = "404", description = "Recompensa no encontrada")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id).map(r -> ResponseEntity.ok(toModel(r))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar recompensas de un usuario")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(@PathVariable Long usuarioId) {
        List<EntityModel<Recompensa>> modelos = recompensaService.listarRecompensasPorUsuario(usuarioId).stream().map(this::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
                linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar una recompensa")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Recompensa eliminada")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> model = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel());
        if (recompensa.getUsuario() != null && recompensa.getUsuario().getId() != null) {
            model.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(recompensa.getUsuario().getId())).withRel("recompensas-usuario"));
        }
        return model;
    }
}
