package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaServiceImplTest {

    @Mock private MascotaRepository mascotaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private MascotaServiceImpl mascotaService;

    @Test
    void registrarMascota_debeAsignarPropietario() {
        Usuario propietario = Usuario.builder().id(10L).email("cliente@petsalud.cl").build();
        Mascota mascota = Mascota.builder().nombre("Milo").especie("Gato").build();

        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(propietario));
        when(mascotaRepository.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota resultado = mascotaService.registrarMascota(mascota, 10L);

        assertSame(propietario, resultado.getPropietario());
        assertEquals("Milo", resultado.getNombre());
    }

    @Test
    void registrarMascota_debeFallarSiPropietarioNoExiste() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(new Mascota(), 10L));
        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void actualizarMascota_debeActualizarCamposPermitidos() {
        Mascota actual = Mascota.builder().id(1L).nombre("Milo").especie("Gato").build();
        Mascota cambios = Mascota.builder()
                .nombre("Milo II")
                .especie("Gato")
                .raza("Europeo")
                .fechaNacimiento(LocalDate.of(2022, 4, 1))
                .sexo("M")
                .build();

        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(mascotaRepository.save(actual)).thenReturn(actual);

        Mascota resultado = mascotaService.actualizarMascota(1L, cambios);

        assertEquals("Milo II", resultado.getNombre());
        assertEquals("Europeo", resultado.getRaza());
        assertEquals(LocalDate.of(2022, 4, 1), resultado.getFechaNacimiento());
    }

    @Test
    void actualizarMascota_debeFallarSiNoExiste() {
        when(mascotaRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(1L, new Mascota()));
    }
}
