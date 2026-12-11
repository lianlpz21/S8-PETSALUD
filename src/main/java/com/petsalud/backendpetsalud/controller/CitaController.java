package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Gestión de citas médicas de PETSALUD")
@SecurityRequirement(name = "basicAuth")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Agendar una cita", description = "Crea una cita para una mascota con un veterinario.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Cita agendada"), @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(@RequestParam Long mascotaId,
                                                          @RequestParam Long veterinarioId,
                                                          @RequestParam String fechaHora,
                                                          @RequestParam String motivo) {
        Cita cita = citaService.agendarCita(mascotaId, veterinarioId, LocalDateTime.parse(fechaHora), motivo);
        return ResponseEntity.ok(toModel(cita));
    }

    @Operation(summary = "Listar todas las citas")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        return ResponseEntity.ok(toCollection(citaService.listarTodasLasCitas()));
    }

    @Operation(summary = "Obtener una cita por ID")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Cita encontrada"), @ApiResponse(responseCode = "404", description = "Cita no encontrada")})
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id).map(c -> ResponseEntity.ok(toModel(c))).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar el estado de una cita")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Estado actualizado"), @ApiResponse(responseCode = "404", description = "Cita no encontrada")})
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(@PathVariable Long id, @RequestParam String estado) {
        return ResponseEntity.ok(toModel(citaService.actualizarEstadoCita(id, estado)));
    }

    @Operation(summary = "Cancelar una cita")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Cita eliminada")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar citas de una mascota")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        return ResponseEntity.ok(toCollection(citaService.listarCitasPorMascota(mascotaId))
                .add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota")));
    }

    @Operation(summary = "Listar citas de un veterinario")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")})
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        return ResponseEntity.ok(toCollection(citaService.listarCitasPorVeterinario(veterinarioId)));
    }

    @Operation(summary = "Listar citas entre dos fechas")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"), @ApiResponse(responseCode = "400", description = "Formato de fecha inválido")})
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(@RequestParam String inicio, @RequestParam String fin) {
        return ResponseEntity.ok(toCollection(citaService.listarCitasEntreFechas(LocalDateTime.parse(inicio), LocalDateTime.parse(fin))));
    }

    private EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> model = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"));
        if (cita.getMascota() != null && cita.getMascota().getId() != null) {
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(cita.getMascota().getId())).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(cita.getMascota().getId())).withRel("expediente-mascota"));
        }
        return model;
    }

    private CollectionModel<EntityModel<Cita>> toCollection(List<Cita> citas) {
        List<EntityModel<Cita>> modelos = citas.stream().map(this::toModel).toList();
        return CollectionModel.of(modelos, linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel());
    }
}
