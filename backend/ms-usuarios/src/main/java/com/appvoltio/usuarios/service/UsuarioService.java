package com.appvoltio.usuarios.service;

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
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private static final String ADMIN_USUARIO = "admin";
    private static final String ADMIN_CLAVE = "admin123";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void crearAdministradorInicial() {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setUsuario(ADMIN_USUARIO);
            admin.setClave(passwordEncoder.encode(ADMIN_CLAVE));
            admin.setEsAdmin(true);
            usuarioRepository.save(admin);
        }
    }

    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsuarioIgnoreCase(request.usuario().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(request.clave(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return UsuarioResponse.desde(usuario);
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll(Sort.by("usuario")).stream()
                .map(UsuarioResponse::desde)
                .toList();
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String nombre = request.usuario().trim();
        validarNombreLibre(nombre, null);

        Usuario usuario = new Usuario();
        usuario.setUsuario(nombre);
        usuario.setClave(passwordEncoder.encode(request.clave()));
        usuario.setEsAdmin(false);
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request) {
        Usuario usuario = buscar(id);
        String nombre = request.usuario().trim();
        validarNombreLibre(nombre, id);

        usuario.setUsuario(nombre);
        if (request.clave() != null && !request.clave().isBlank()) {
            if (request.clave().length() < 4) {
                throw new SolicitudInvalidaException("La contraseña debe tener al menos 4 caracteres");
            }
            usuario.setClave(passwordEncoder.encode(request.clave()));
        }
        return UsuarioResponse.desde(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        if (usuario.isEsAdmin()) {
            throw new ConflictoException("No se puede eliminar al administrador");
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    private void validarNombreLibre(String nombre, Long idActual) {
        usuarioRepository.findByUsuarioIgnoreCase(nombre).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new ConflictoException("Ese usuario ya existe");
            }
        });
    }
}
