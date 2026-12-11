package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UsuarioServiceImpl usuarioService;

    @Test
    void registrarUsuario_debeHashearPasswordYForzarRolCliente() {
        Usuario usuario = Usuario.builder()
                .email("cliente@petsalud.cl")
                .password("Clave123!")
                .rol(Rol.ADMIN)
                .build();

        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Clave123!")).thenReturn("HASH_BCRYPT");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.registrarUsuario(usuario);

        assertEquals("HASH_BCRYPT", resultado.getPassword());
        assertEquals(Rol.CLIENTE, resultado.getRol());
        verify(passwordEncoder).encode("Clave123!");
    }

    @Test
    void registrarUsuario_debeFallarSiEmailYaExiste() {
        Usuario usuario = Usuario.builder().email("repetido@petsalud.cl").password("123").build();
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(new Usuario()));

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(usuario));
        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }
}
