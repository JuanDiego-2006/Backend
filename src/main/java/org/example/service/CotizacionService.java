package org.example.service;

import org.example.models.Contratacion;
import org.example.models.Cotizacion;
import org.example.models.SolicitudCotizacion;
import org.example.repository.ContratacionRepository;
import org.example.repository.CotizacionRepository;
import org.example.repository.SolicitudCotizacionRepository;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

public class CotizacionService {

    private final CotizacionRepository cotizacionRepo;
    private final ContratacionRepository contratacionRepo;
    private final SolicitudCotizacionRepository solicitudRepo;

    public CotizacionService(CotizacionRepository cotizacionRepo, ContratacionRepository contratacionRepo, SolicitudCotizacionRepository solicitudRepo) {
        this.cotizacionRepo = cotizacionRepo;
        this.contratacionRepo = contratacionRepo;
        this.solicitudRepo = solicitudRepo;
    }

    public Cotizacion createQuote(Cotizacion c) throws SQLException {
        c.setEstadoId(1);
        cotizacionRepo.save(c);

        solicitudRepo.updateStatus(c.getSolicitudId(), 4);

        return c;
    }

    public List<Cotizacion> getQuotesForMusico(int musicoId) throws SQLException {
        return cotizacionRepo.findByMusicoId(musicoId);
    }

    public List<Cotizacion> getQuotesForCliente(int clienteId) throws SQLException {
        return cotizacionRepo.findByClienteId(clienteId);
    }

    public Contratacion acceptQuote(int cotizacionId) throws SQLException {
        Cotizacion cot = cotizacionRepo.findById(cotizacionId);
        if (cot == null) throw new IllegalArgumentException("Cotización no encontrada");

        if (cot.getEstadoId() != 1 && cot.getEstadoId() != 2) {
            throw new IllegalStateException("La cotización no está en estado válida para aceptar");
        }

        cotizacionRepo.updateStatus(cotizacionId, 3);

        SolicitudCotizacion solicitud = solicitudRepo.findById(cot.getSolicitudId());

        Contratacion contrato = new Contratacion();
        contrato.setCotizacionId(cotizacionId);
        contrato.setFechaEventoInicio(solicitud.getFechaEventoDeseada());

        long duracionMillis = (long) (solicitud.getDuracionEstimadaHoras() * 3600000);
        contrato.setFechaEventoFin(new Timestamp(solicitud.getFechaEventoDeseada().getTime() + duracionMillis));

        contrato.setDireccionEvento("Ubicación según solicitud ID: " + solicitud.getCiudadEventoId());

        contrato.setMontoTotal(cot.getMontoTotal());
        contrato.setMontoAdelantoRequerido(cot.getMontoTotal() * 0.50);
        contrato.setEstadoId(1);

        contrato.setFechaLimitePago(Timestamp.valueOf(LocalDateTime.now().plusDays(3)));

        contratacionRepo.save(contrato);
        return contrato;
    }

    public void rejectQuote(int cotizacionId) throws SQLException {
        cotizacionRepo.updateStatus(cotizacionId, 4);
    }
}