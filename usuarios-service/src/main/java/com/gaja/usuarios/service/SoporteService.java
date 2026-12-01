package com.gaja.usuarios.service;

import com.gaja.usuarios.model.SolicitudSoporte;
import com.gaja.usuarios.repo.SolicitudSoporteRepository;
import com.gaja.usuarios.security.AuthUser;
import com.gaja.usuarios.model.ContactoSoporte;
import com.gaja.usuarios.repo.ContactoSoporteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SoporteService {
    private static final List<String> CATEGORIAS = List.of("Reservas", "Mi cuenta", "Notificaciones", "Una cancha o espacio", "Otro");
    private final SolicitudSoporteRepository solicitudes;
    private final ContactoSoporteRepository contactos;

    public SoporteService(SolicitudSoporteRepository solicitudes, ContactoSoporteRepository contactos) {
        this.solicitudes = solicitudes;
        this.contactos = contactos;
    }

    @Transactional
    public SolicitudSoporte crear(AuthUser usuario, String asunto, String categoria, String descripcion, Long reservaId) {
        String tema = categoria.trim();
        if (!CATEGORIAS.contains(tema)) {
            throw new IllegalArgumentException("Selecciona una categoría válida");
        }
        return solicitudes.save(new SolicitudSoporte(usuario.id(), usuario.email(), asunto.trim(), tema,
                descripcion.trim(), reservaId));
    }

    @Transactional(readOnly = true)
    public List<SolicitudSoporte> propias(Long usuarioId) {
        return solicitudes.findByUsuarioIdOrderByIdDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<SolicitudSoporte> todas() {
        return solicitudes.findAllByOrderByIdDesc();
    }

    @Transactional
    public SolicitudSoporte responder(Long id, String respuesta) {
        SolicitudSoporte solicitud = buscarParaActualizar(id);
        if (solicitud.getEstado() == SolicitudSoporte.Estado.RESUELTA) {
            throw new ConflictException("La solicitud ya está resuelta");
        }
        solicitud.responder(respuesta.trim());
        return solicitud;
    }

    @Transactional
    public SolicitudSoporte resolver(Long id) {
        SolicitudSoporte solicitud = buscarParaActualizar(id);
        if (solicitud.getRespuesta() == null) {
            throw new ConflictException("Primero envía una respuesta");
        }
        solicitud.resolver();
        return solicitud;
    }

    @Transactional
    public ContactoSoporte contacto() {
        return contactos.findById(1L).orElseGet(() -> contactos.save(
                new ContactoSoporte("reservas@escuelamilitar.cl", "+56 2 2345 6789", "Lunes a viernes · 08:00–18:00")));
    }

    @Transactional
    public ContactoSoporte guardarContacto(String correo, String telefono, String horario) {
        ContactoSoporte contacto = contacto();
        contacto.actualizar(correo.trim(), telefono.trim(), horario.trim());
        return contacto;
    }

    private SolicitudSoporte buscarParaActualizar(Long id) {
        return solicitudes.findOneById(id).orElseThrow(() -> new NotFoundException("Solicitud no encontrada"));
    }
}
