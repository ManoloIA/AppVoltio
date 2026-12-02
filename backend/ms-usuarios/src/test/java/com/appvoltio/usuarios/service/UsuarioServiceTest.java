package com.appvoltio.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.appvoltio.usuarios.dto.ActualizarUsuarioRequest;
import com.appvoltio.usuarios.dto.LoginRequest;
import com.appvoltio.usuarios.dto.UsuarioRequest;
import com.appvoltio.usuarios.dto.UsuarioResponse;
import com.appvoltio.usuarios.exception.ConflictoException;
import com.appvoltio.usuarios.exception.CredencialesInvalidasException;
import com.appvoltio.usuarios.exception.RecursoNoEncontradoException;
import com.appvoltio.usuarios.exception.SolicitudInvalidaException;
import com.appvoltio.usuarios.model.Usuario;
import com.appvoltio.usuarios.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private UsuarioService usuarioService;

    @BeforeEach
    void preparar() {
        usuarioService = new UsuarioService(usuarioRepository, encoder);
    }

    private Usuario usuario(Long id, String nombre, String clave, boolean admin) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setUsuario(nombre);
        u.setClave(encoder.encode(clave));
        u.setEsAdmin(admin);
        return u;
    }

    @Test
    void crearAdministradorInicialCreaAdminSiLaTablaEstaVacia() {
        when(usuarioRepository.count()).thenReturn(0L);

        usuarioService.crearAdministradorInicial();

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void crearAdministradorInicialNoHaceNadaSiYaHayUsuarios() {
        when(usuarioRepository.count()).thenReturn(3L);

        usuarioService.crearAdministradorInicial();

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void loginDevuelveElUsuarioConCredencialesCorrectas() {
        when(usuarioRepository.findByUsuarioIgnoreCase("admin"))
                .thenReturn(Optional.of(usuario(1L, "admin", "admin123", true)));

        UsuarioResponse respuesta = usuarioService.login(new LoginRequest(" admin ", "admin123"));

        assertEquals("admin", respuesta.usuario());
        assertTrue(respuesta.esAdmin());
    }

    @Test
    void loginFallaConClaveIncorrecta() {
        when(usuarioRepository.findByUsuarioIgnoreCase("admin"))
                .thenReturn(Optional.of(usuario(1L, "admin", "admin123", true)));

        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioService.login(new LoginRequest("admin", "otra")));
    }

    @Test
    void loginFallaSiElUsuarioNoExiste() {
        when(usuarioRepository.findByUsuarioIgnoreCase("nadie")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> usuarioService.login(new LoginRequest("nadie", "1234")));
    }

    @Test
    void crearGuardaUnTecnicoConLaClaveCifrada() {
        when(usuarioRepository.findByUsuarioIgnoreCase("tecnico1")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario u = invocation.getArgument(0);
            u.setId(2L);
            assertTrue(encoder.matches("1234", u.getClave()));
            return u;
        });

        UsuarioResponse respuesta = usuarioService.crear(new UsuarioRequest("tecnico1", "1234"));

        assertEquals(2L, respuesta.id());
        assertFalse(respuesta.esAdmin());
    }

    @Test
    void crearFallaSiElUsuarioYaExiste() {
        when(usuarioRepository.findByUsuarioIgnoreCase("admin"))
                .thenReturn(Optional.of(usuario(1L, "admin", "admin123", true)));

        assertThrows(ConflictoException.class,
                () -> usuarioService.crear(new UsuarioRequest("admin", "1234")));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void listarDevuelveTodosLosUsuarios() {
        when(usuarioRepository.findAll(Sort.by("usuario")))
                .thenReturn(List.of(usuario(1L, "admin", "admin123", true), usuario(2L, "tecnico1", "1234", false)));

        assertEquals(2, usuarioService.listar().size());
    }

    @Test
    void actualizarCambiaNombreYClave() {
        Usuario existente = usuario(2L, "tecnico1", "1234", false);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByUsuarioIgnoreCase("tecnico2")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse respuesta = usuarioService.actualizar(2L, new ActualizarUsuarioRequest("tecnico2", "5678"));

        assertEquals("tecnico2", respuesta.usuario());
        assertTrue(encoder.matches("5678", existente.getClave()));
    }

    @Test
    void actualizarConservaLaClaveSiVieneVacia() {
        Usuario existente = usuario(2L, "tecnico1", "1234", false);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.findByUsuarioIgnoreCase("tecnico1")).thenReturn(Optional.of(existente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        usuarioService.actualizar(2L, new ActualizarUsuarioRequest("tecnico1", ""));

        assertTrue(encoder.matches("1234", existente.getClave()));
    }

    @Test
    void actualizarFallaSiLaClaveEsMuyCorta() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario(2L, "tecnico1", "1234", false)));
        when(usuarioRepository.findByUsuarioIgnoreCase("tecnico1")).thenReturn(Optional.empty());

        assertThrows(SolicitudInvalidaException.class,
                () -> usuarioService.actualizar(2L, new ActualizarUsuarioRequest("tecnico1", "12")));
    }

    @Test
    void actualizarFallaSiElNombreEsDeOtroUsuario() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario(2L, "tecnico1", "1234", false)));
        when(usuarioRepository.findByUsuarioIgnoreCase("admin"))
                .thenReturn(Optional.of(usuario(1L, "admin", "admin123", true)));

        assertThrows(ConflictoException.class,
                () -> usuarioService.actualizar(2L, new ActualizarUsuarioRequest("admin", null)));
    }

    @Test
    void actualizarFallaSiNoExiste() {
        when(usuarioRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> usuarioService.actualizar(9L, new ActualizarUsuarioRequest("x", null)));
    }

    @Test
    void eliminarBorraUnTecnico() {
        Usuario tecnico = usuario(2L, "tecnico1", "1234", false);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(tecnico));

        usuarioService.eliminar(2L);

        verify(usuarioRepository).delete(tecnico);
    }

    @Test
    void eliminarNoPermiteBorrarAlAdministrador() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(1L, "admin", "admin123", true)));

        assertThrows(ConflictoException.class, () -> usuarioService.eliminar(1L));
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }
}
