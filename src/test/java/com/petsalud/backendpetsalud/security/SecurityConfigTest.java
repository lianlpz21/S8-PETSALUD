package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.service.CitaService;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import com.petsalud.backendpetsalud.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CitaController.class,
        ExpedienteMedicoController.class,
        UsuarioController.class
})
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private CitaService citaService;
    @MockBean private ExpedienteMedicoService expedienteMedicoService;
    @MockBean private UsuarioService usuarioService;
    @MockBean private UsuarioDetailsService usuarioDetailsService;

    @Test
    void endpointProtegido_sinAutenticacion_debeRetornar401() throws Exception {
        mockMvc.perform(get("/api/citas/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void expediente_conRolCliente_debeRetornar403() throws Exception {
        mockMvc.perform(get("/api/expedientes/mascota/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "vet@petsalud.cl", authorities = "VETERINARIO")
    void expediente_conRolVeterinario_debePermitirAcceso() throws Exception {
        when(expedienteMedicoService.listarRegistrosPorMascota(1L))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/expedientes/mascota/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente@petsalud.cl", authorities = "CLIENTE")
    void listadoUsuarios_conRolCliente_debeRetornar403() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@petsalud.cl", authorities = "ADMIN")
    void listadoUsuarios_conRolAdmin_debePermitirAcceso() throws Exception {
        when(usuarioService.listarUsuarios()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk());
    }
}
