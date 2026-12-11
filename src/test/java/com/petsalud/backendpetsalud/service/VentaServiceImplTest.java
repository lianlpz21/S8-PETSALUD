package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock private VentaRepository ventaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ProductoRepository productoRepository;
    @InjectMocks private VentaServiceImpl ventaService;

    @Test
    void realizarVenta_debeCalcularTotalYDescontarStock() {
        Usuario usuario = Usuario.builder().id(1L).build();
        Producto alimento = Producto.builder().id(10L).nombre("Alimento").precio(new BigDecimal("10.50")).stock(3).build();
        Producto accesorio = Producto.builder().id(11L).nombre("Correa").precio(new BigDecimal("5.00")).stock(2).build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(productoRepository.findAllById(List.of(10L, 11L))).thenReturn(List.of(alimento, accesorio));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = ventaService.realizarVenta(1L, List.of(10L, 11L));

        assertEquals(new BigDecimal("15.50"), resultado.getTotal());
        assertEquals(2, alimento.getStock());
        assertEquals(1, accesorio.getStock());
        assertSame(usuario, resultado.getUsuario());
        assertNotNull(resultado.getFecha());
        verify(productoRepository, times(2)).save(any(Producto.class));
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void realizarVenta_debeFallarSiUsuarioNoExiste() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(99L, List.of(10L)));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void realizarVenta_debeFallarSiFaltaUnProducto() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(new Usuario()));
        when(productoRepository.findAllById(List.of(10L, 11L)))
                .thenReturn(List.of(Producto.builder().id(10L).build()));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L, 11L)));
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void realizarVenta_debeFallarSiNoHayStock() {
        Producto producto = Producto.builder()
                .id(10L).nombre("Medicamento").precio(new BigDecimal("20.00")).stock(0).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(new Usuario()));
        when(productoRepository.findAllById(List.of(10L))).thenReturn(List.of(producto));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L)));

        assertTrue(ex.getMessage().contains("no tiene stock"));
        verify(ventaRepository, never()).save(any());
    }
}
