package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock private CitaRepository citaRepository;
    @Mock private MascotaRepository mascotaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private CitaServiceImpl citaService;

    @Test
    void agendarCita_debeCrearCitaAgendada() {
        Mascota mascota = Mascota.builder().id(1L).nombre("Luna").build();
        Usuario veterinario = Usuario.builder().id(2L).email("vet@petsalud.cl").build();
        LocalDateTime fecha = LocalDateTime.of(2026, 12, 10, 10, 30);

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.agendarCita(1L, 2L, fecha, "Control anual");

        assertEquals("Agendada", resultado.getEstado());
        assertEquals(fecha, resultado.getFechaHora());
        assertEquals("Control anual", resultado.getMotivo());
        assertSame(mascota, resultado.getMascota());
        assertSame(veterinario, resultado.getVeterinario());
        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void agendarCita_debeFallarSiMascotaNoExiste() {
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(99L, 2L, LocalDateTime.now(), "Control"));

        assertEquals("Mascota no encontrada", ex.getMessage());
        verifyNoInteractions(citaRepository);
    }

    @Test
    void actualizarEstado_debeCambiarEstado() {
        Cita cita = Cita.builder().id(5L).estado("Agendada").build();
        when(citaRepository.findById(5L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(cita)).thenReturn(cita);

        Cita resultado = citaService.actualizarEstadoCita(5L, "Completada");

        assertEquals("Completada", resultado.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void actualizarEstado_debeFallarSiCitaNoExiste() {
        when(citaRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(5L, "Cancelada"));
    }
}
