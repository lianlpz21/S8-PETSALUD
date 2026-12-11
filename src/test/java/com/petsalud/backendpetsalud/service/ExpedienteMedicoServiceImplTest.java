package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceImplTest {

    @Mock private ExpedienteMedicoRepository expedienteMedicoRepository;
    @Mock private MascotaRepository mascotaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private ExpedienteMedicoServiceImpl expedienteService;

    @Test
    void agregarRegistro_debeAsociarMascotaVeterinarioYFecha() {
        Mascota mascota = Mascota.builder().id(1L).build();
        Usuario veterinario = Usuario.builder().id(2L).build();
        ExpedienteMedico registro = ExpedienteMedico.builder()
                .diagnostico("Dermatitis")
                .tratamiento("Tratamiento tópico")
                .descripcion("Control clínico")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteMedicoRepository.save(any(ExpedienteMedico.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico resultado = expedienteService.agregarRegistro(1L, 2L, registro);

        assertSame(mascota, resultado.getMascota());
        assertSame(veterinario, resultado.getVeterinario());
        assertNotNull(resultado.getFecha());
        assertEquals("Dermatitis", resultado.getDiagnostico());
    }

    @Test
    void agregarRegistro_debeFallarSiMascotaNoExiste() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> expedienteService.agregarRegistro(1L, 2L, new ExpedienteMedico()));
        verifyNoInteractions(expedienteMedicoRepository);
    }

    @Test
    void agregarRegistro_debeFallarSiVeterinarioNoExiste() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(new Mascota()));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> expedienteService.agregarRegistro(1L, 2L, new ExpedienteMedico()));

        assertEquals("Veterinario no encontrado", ex.getMessage());
    }

    @Test
    void listarRegistros_debeRetornarRegistrosDeMascota() {
        when(expedienteMedicoRepository.findByMascotaId(1L))
                .thenReturn(List.of(new ExpedienteMedico(), new ExpedienteMedico()));

        assertEquals(2, expedienteService.listarRegistrosPorMascota(1L).size());
    }
}
