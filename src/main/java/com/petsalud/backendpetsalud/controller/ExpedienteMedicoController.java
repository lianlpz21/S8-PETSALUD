package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes médicos", description = "Diagnósticos, tratamientos y observaciones de las mascotas")
@SecurityRequirement(name = "basicAuth")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Operation(summary = "Agregar un registro al expediente médico")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Registro creado"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(@RequestParam Long mascotaId,
                                                                          @RequestParam Long veterinarioId,
                                                                          @RequestBody ExpedienteMedico registro) {
        return ResponseEntity.ok(toModel(expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro)));
    }

    @Operation(summary = "Listar todos los expedientes médicos")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosRegistros() {
        return ResponseEntity.ok(toCollection(expedienteMedicoService.listarTodosLosRegistros()));
    }

    @Operation(summary = "Obtener un registro médico por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Registro encontrado"), @ApiResponse(responseCode = "404", description = "Registro no encontrado")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id).map(e -> ResponseEntity.ok(toModel(e))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar registros médicos de una mascota")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        return ResponseEntity.ok(toCollection(expedienteMedicoService.listarRegistrosPorMascota(mascotaId))
                .add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota")));
    }

    @Operation(summary = "Eliminar un registro médico")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Registro eliminado")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<ExpedienteMedico> toModel(ExpedienteMedico expediente) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(expediente,
                linkTo(methodOn(ExpedienteMedicoController.class).obtenerRegistroPorId(expediente.getId())).withSelfRel(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withRel("expedientes"));
        if (expediente.getMascota() != null && expediente.getMascota().getId() != null) {
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(expediente.getMascota().getId())).withRel("mascota"));
            model.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(expediente.getMascota().getId())).withRel("citas-mascota"));
        }
        return model;
    }

    private CollectionModel<EntityModel<ExpedienteMedico>> toCollection(List<ExpedienteMedico> expedientes) {
        List<EntityModel<ExpedienteMedico>> modelos = expedientes.stream().map(this::toModel).toList();
        return CollectionModel.of(modelos, linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withSelfRel());
    }
}
