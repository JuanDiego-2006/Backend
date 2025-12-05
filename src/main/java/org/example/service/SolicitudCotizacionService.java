package org.example.service;

import org.example.models.Contratacion;
import org.example.models.Cotizacion;
import org.example.models.SolicitudCotizacion;
import org.example.repository.ContratacionRepository;
import org.example.repository.CotizacionRepository;
import org.example.repository.SolicitudCotizacionRepository;
import org.example.repository.BloqueoAgendaRepository;
import org.example.models.BloqueoAgenda;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SolicitudCotizacionService {
    private final SolicitudCotizacionRepository solicitudRepository;
    private final CotizacionRepository cotizacionRepo;
    private final ContratacionRepository contratacionRepo;

    private final BloqueoAgendaRepository bloqueoRepo;

    public SolicitudCotizacionService(SolicitudCotizacionRepository solicitudRepository,
                                      CotizacionRepository cotizacionRepo,
                                      ContratacionRepository contratacionRepo,
                                      BloqueoAgendaRepository bloqueoRepo) {
        this.solicitudRepository = solicitudRepository;
        this.cotizacionRepo = cotizacionRepo;
        this.contratacionRepo = contratacionRepo;
        this.bloqueoRepo = bloqueoRepo;
    }

    public SolicitudCotizacion createSolicitud(SolicitudCotizacion solicitud) throws SQLException {
        if (!isDateAvailable(solicitud)) {
            throw new IllegalArgumentException("La fecha y hora seleccionadas ya están ocupadas en la agenda del músico.");
        }

        solicitud.setEstadoId(1);
        return solicitudRepository.save(solicitud);
    }

    private boolean isDateAvailable(SolicitudCotizacion sol) throws SQLException {
        long durationMillis = (long) (sol.getDuracionEstimadaHoras() * 3600000);
        long startReq = sol.getFechaEventoDeseada().getTime();
        long endReq = startReq + durationMillis;

        int musicoId = sol.getMusicoId();

        List<BloqueoAgenda> bloqueos = bloqueoRepo.findByMusicoId(musicoId);
        for (BloqueoAgenda b : bloqueos) {
            long startBlock = b.getFechaInicio().getTime();
            long endBlock = b.getFechaFin().getTime();

            if (startReq < endBlock && endReq > startBlock) {
                return false;
            }
        }

        List<Contratacion> contratos = contratacionRepo.findByUserId(musicoId, 2);
        for (Contratacion c : contratos) {
            if (c.getEstadoId() == 2 || c.getEstadoId() == 1) {
                long startCon = c.getFechaEventoInicio().getTime();
                long endCon = c.getFechaEventoFin().getTime();

                if (startReq < endCon && endReq > startCon) {
                    return false; // Está ocupado
                }
            }
        }

        return true; // Está libre
    }

    public List<SolicitudCotizacion> getSolicitudesForMusico(int musicoId) throws SQLException {
        return solicitudRepository.findByMusicoId(musicoId);
    }

    public List<SolicitudCotizacion> getSolicitudesForCliente(int clienteId) throws SQLException {
        return solicitudRepository.findByClienteId(clienteId);
    }

    public boolean updateSolicitudStatus(int solicitudId, int nuevoEstadoId) throws SQLException {
        solicitudRepository.updateStatus(solicitudId, nuevoEstadoId);

        if (nuevoEstadoId == 3) {
            ensureContractExists(solicitudId);
        }

        return true;
    }

    private void ensureContractExists(int solicitudId) throws SQLException {
        SolicitudCotizacion sol = solicitudRepository.findById(solicitudId);
        if (sol == null) return;

        Cotizacion cot = cotizacionRepo.findBySolicitudId(solicitudId);
        if (cot == null) {
            cot = new Cotizacion();
            cot.setSolicitudId(solicitudId);
            cot.setMusicoId(sol.getMusicoId());
            cot.setClienteId(sol.getClienteId());

            double precio = 0;
            try {
                Pattern p = Pattern.compile("Total Estimado:\\s*\\$([\\d,]+(\\.\\d{1,2})?)");
                Matcher m = p.matcher(sol.getDetallesPeticion());
                if (m.find()) {
                    precio = Double.parseDouble(m.group(1).replace(",", ""));
                }
            } catch(Exception e) { System.out.println("Error parseando precio: " + e.getMessage()); }

            if (precio == 0) precio = 1500;

            cot.setMontoTotal(precio);
            cot.setEstadoId(3);
            cot.setDetallesCotizacion("Generada automáticamente al aceptar solicitud.");
            cot.setFechaCreacion(new Timestamp(System.currentTimeMillis()));

            cot.setPrecioPaqueteSnapshot(precio);
            cot.setCostoTraslado(0);
            cot.setCostoManualAdicional(0);

            cotizacionRepo.save(cot);
        }

        Contratacion contrato = contratacionRepo.findBySolicitudId(solicitudId);

        if (contrato == null) {
            contrato = new Contratacion();
            contrato.setCotizacionId(cot.getCotizacionId());
            contrato.setFechaEventoInicio(sol.getFechaEventoDeseada());

            long duracionMillis = (long) (sol.getDuracionEstimadaHoras() * 3600000);
            contrato.setFechaEventoFin(new Timestamp(sol.getFechaEventoDeseada().getTime() + duracionMillis));

            String direccionReal = "Ubicación ID: " + sol.getCiudadEventoId();
            try {
                java.util.regex.Pattern p = java.util.regex.Pattern.compile("Dirección Exacta:\\s*(.*)");
                java.util.regex.Matcher m = p.matcher(sol.getDetallesPeticion());
                if (m.find()) {
                    direccionReal = m.group(1).trim();
                }
            } catch (Exception e) {}

            contrato.setDireccionEvento(direccionReal);            contrato.setMontoTotal(cot.getMontoTotal());
            contrato.setMontoAdelantoRequerido(cot.getMontoTotal() * 0.40);
            contrato.setEstadoId(1);

            contrato.setFechaLimitePago(Timestamp.valueOf(LocalDateTime.now().plusDays(2)));

            contratacionRepo.save(contrato);
            System.out.println("Contrato generado automáticamente para Solicitud ID: " + solicitudId);
        }
    }
}