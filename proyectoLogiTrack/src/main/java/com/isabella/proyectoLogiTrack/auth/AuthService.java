package com.isabella.proyectoLogiTrack.auth;

import com.isabella.proyectoLogiTrack.dto.request.LoginRequest;
import com.isabella.proyectoLogiTrack.dto.request.RegistroRequest;
import com.isabella.proyectoLogiTrack.dto.response.LoginResponse;
import com.isabella.proyectoLogiTrack.dto.response.RegistroResponse;
import com.isabella.proyectoLogiTrack.exception.CredencialesInvalidasException;
import com.isabella.proyectoLogiTrack.exception.RecursoDuplicadoException;
import com.isabella.proyectoLogiTrack.model.Administrador;
import com.isabella.proyectoLogiTrack.model.Empleado;
import com.isabella.proyectoLogiTrack.model.EstadoSolicitud;
import com.isabella.proyectoLogiTrack.model.SolicitudRegistro;
import com.isabella.proyectoLogiTrack.model.TipoPersona;
import com.isabella.proyectoLogiTrack.repository.AdministradorRepository;
import com.isabella.proyectoLogiTrack.repository.EmpleadoRepository;
import com.isabella.proyectoLogiTrack.repository.PersonaRepository;
import com.isabella.proyectoLogiTrack.repository.SolicitudRegistroRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AdministradorRepository administradorRepository;
    private final EmpleadoRepository empleadoRepository;
    private final PersonaRepository personaRepository;
    private final SolicitudRegistroRepository solicitudRegistroRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AdministradorRepository administradorRepository,
                       EmpleadoRepository empleadoRepository,
                       PersonaRepository personaRepository,
                       SolicitudRegistroRepository solicitudRegistroRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.administradorRepository = administradorRepository;
        this.empleadoRepository = empleadoRepository;
        this.personaRepository = personaRepository;
        this.solicitudRegistroRepository = solicitudRegistroRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        return switch (request.rol()) {
            case ADMIN -> loginAdministrador(request);
            case EMPLEADO -> loginEmpleado(request);
        };
    }

    @Transactional
    public RegistroResponse registrar(RegistroRequest request) {

        // El documento no puede estar registrado ni solicitado
        if (personaRepository.existsByDocumento(request.documento())
                || solicitudRegistroRepository.existsByDocumento(request.documento())) {
            throw new RecursoDuplicadoException(
                    "Ya existe una persona o solicitud con ese documento");
        }

        // El usuario no puede estar ocupado por ningún rol
        if (administradorRepository.existsByUsername(request.username())
                || empleadoRepository.existsByUsername(request.username())
                || solicitudRegistroRepository.existsByUsername(request.username())) {
            throw new RecursoDuplicadoException("El nombre de usuario ya está en uso");
        }

        // Crear la solicitud (queda pendiente hasta que un admin la apruebe)
        SolicitudRegistro solicitud = new SolicitudRegistro();
        solicitud.setNombre(request.nombre().trim());
        solicitud.setApellido(request.apellido().trim());
        solicitud.setDocumento(request.documento().trim());
        solicitud.setUsername(request.username().trim());

        // Solo se guarda el hash de la contraseña
        solicitud.setPasswordHash(passwordEncoder.encode(request.password()));
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);

        solicitudRegistroRepository.save(solicitud);

        return new RegistroResponse(
                "Solicitud de registro enviada. Espera la aprobación de un administrador.");
    }

    private LoginResponse loginAdministrador(LoginRequest request) {
        Administrador admin = administradorRepository.findByUsername(request.username())
                .filter(a -> passwordEncoder.matches(request.password(), a.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);

        String token = jwtService.generateToken(
                admin.getId(), admin.getUsername(), TipoPersona.ADMIN);

        return new LoginResponse(
                token,
                TipoPersona.ADMIN.name(),
                admin.getId(),
                admin.getNombre() + " " + admin.getApellido(),
                null);
    }

    private LoginResponse loginEmpleado(LoginRequest request) {
        Empleado empleado = empleadoRepository.findByUsername(request.username())
                .filter(e -> passwordEncoder.matches(request.password(), e.getPassword()))
                .orElseThrow(CredencialesInvalidasException::new);

        String token = jwtService.generateToken(
                empleado.getId(), empleado.getUsername(), TipoPersona.EMPLEADO);

        return new LoginResponse(
                token,
                TipoPersona.EMPLEADO.name(),
                empleado.getId(),
                empleado.getNombre() + " " + empleado.getApellido(),
                empleado.getBodega().getId());
    }
}