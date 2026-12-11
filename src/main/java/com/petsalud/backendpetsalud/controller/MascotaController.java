package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de información de las mascotas")
@SecurityRequirement(name = "basicAuth")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Operation(summary = "Registrar una mascota")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Mascota registrada"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(@PathVariable Long propietarioId, @RequestBody Mascota mascota) {
        return ResponseEntity.ok(toModel(mascotaService.registrarMascota(mascota, propietarioId)));
    }

    @Operation(summary = "Obtener una mascota por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Mascota encontrada"), @ApiResponse(responseCode = "404", description = "Mascota no encontrada")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id).map(m -> ResponseEntity.ok(toModel(m))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar los datos de una mascota")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Mascota actualizada"), @ApiResponse(responseCode = "404", description = "Mascota no encontrada")})
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        return ResponseEntity.ok(toModel(mascotaService.actualizarMascota(id, mascota)));
    }

    @Operation(summary = "Eliminar una mascota")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Mascota eliminada")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar mascotas por propietario")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(@PathVariable Long propietarioId) {
        List<EntityModel<Mascota>> modelos = mascotaService.listarMascotasPorPropietario(propietarioId).stream().map(this::toModel).toList();
        return ResponseEntity.ok(CollectionModel.of(modelos,
                linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }

    private EntityModel<Mascota> toModel(Mascota mascota) {
        return EntityModel.of(mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes"));
    }
}
