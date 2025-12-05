package org.example.service;

import org.example.models.BloqueoAgenda;
import org.example.models.Contratacion;
import org.example.models.Cotizacion;
import org.example.models.SolicitudCotizacion;
import org.example.models.dto.AgendaItem;
import org.example.repository.BloqueoAgendaRepository;
import org.example.repository.ContratacionRepository;
import org.example.repository.CotizacionRepository;
import org.example.repository.SolicitudCotizacionRepository;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BloqueoAgendaService {

    private final BloqueoAgendaRepository bloqueoRepository;
    private final SolicitudCotizacionRepository solicitudRepository;
    private final ContratacionRepository contratacionRepository;
    private final CotizacionRepository cotizacionRepository;

    public BloqueoAgendaService(BloqueoAgendaRepository bloqueoRepository,
                                SolicitudCotizacionRepository solicitudRepository,
                                ContratacionRepository contratacionRepository,
                                CotizacionRepository cotizacionRepository) {
        this.bloqueoRepository = bloqueoRepository;
        this.solicitudRepository = solicitudRepository;
        this.contratacionRepository = contratacionRepository;
        this.cotizacionRepository = cotizacionRepository;
    }

    public BloqueoAgenda createBlock(BloqueoAgenda bloqueo) throws SQLException {
        if (bloqueo.getFechaInicio().after(bloqueo.getFechaFin())) {
            throw new IllegalArgumentException("La fecha de inicio debe ser anterior a la fecha de fin");
        }
        bloqueoRepository.save(bloqueo);
        return bloqueo;
    }

    public boolean deleteBlock(int bloqueoId) throws SQLException {
        BloqueoAgenda existing = bloqueoRepository.findById(bloqueoId);
        if (existing == null) return false;
        bloqueoRepository.delete(bloqueoId);
        return true;
    }

    public List<AgendaItem> getFullAgenda(int musicoId) throws SQLException {
        List<AgendaItem> agenda = new ArrayList<>();
        List<BloqueoAgenda> bloqueos = bloqueoRepository.findByMusicoId(musicoId);
        for (BloqueoAgenda b : bloqueos) {
            agenda.add(new AgendaItem(
                    "BLOQUEO",
                    b.getBloqueoId(),
                    0,
                    b.getFechaInicio(),
                    b.getFechaFin(),
                    b.getMotivo(),
                    4
            ));
        }

        List<SolicitudCotizacion> solicitudes = solicitudRepository.findByMusicoId(musicoId);
        for (SolicitudCotizacion s : solicitudes) {
            if (s.getEstadoId() >= 3 && s.getEstadoId() != 5) {
                long duracionMillis = (long) (s.getDuracionEstimadaHoras() * 60 * 60 * 1000);
                Timestamp fechaFin = new Timestamp(s.getFechaEventoDeseada().getTime() + duracionMillis);

                int contratoId = 0;

                Contratacion contrato = contratacionRepository.findBySolicitudId(s.getSolicitudId());

                if (contrato == null) {
                    System.out.println("⚠️ Detectada solicitud #" + s.getSolicitudId() + " sin contrato. Reparando...");
                    repairMissingContract(s);
                    contrato = contratacionRepository.findBySolicitudId(s.getSolicitudId());
                }

                if (contrato != null) {
                    contratoId = contrato.getContratacionId();
                }

                agenda.add(new AgendaItem(
                        "EVENTO",
                        s.getSolicitudId(),
                        contratoId,
                        s.getFechaEventoDeseada(),
                        fechaFin,
                        "Evento: " + (s.getDetallesPeticion().length() > 20 ? s.getDetallesPeticion().substring(0, 20) + "..." : s.getDetallesPeticion()),
                        s.getEstadoId()
                ));
            }
        }
        return agenda;
    }

    private void repairMissingContract(SolicitudCotizacion sol) throws SQLException {
        Cotizacion cot = cotizacionRepository.findBySolicitudId(sol.getSolicitudId());
        if (cot == null) {
            cot = new Cotizacion();
            cot.setSolicitudId(sol.getSolicitudId());
            cot.setMusicoId(sol.getMusicoId());
            cot.setClienteId(sol.getClienteId());

            double precio = 0;
            try {
                Pattern p = Pattern.compile("Total Estimado:\\s*\\$([\\d,]+(\\.\\d{1,2})?)");
                Matcher m = p.matcher(sol.getDetallesPeticion());
                if (m.find()) {
                    precio = Double.parseDouble(m.group(1).replace(",", ""));
                }
            } catch(Exception e) {}

            if (precio == 0) precio = 1500;

            cot.setMontoTotal(precio);
            cot.setEstadoId(3);
            cot.setDetallesCotizacion("Generada por auto-reparación de agenda.");
            cot.setFechaCreacion(new Timestamp(System.currentTimeMillis()));
            cot.setPrecioPaqueteSnapshot(precio);
            cot.setCostoTraslado(0);
            cot.setCostoManualAdicional(0);

            cotizacionRepository.save(cot);
        }

        Contratacion contrato = new Contratacion();
        contrato.setCotizacionId(cot.getCotizacionId());
        contrato.setFechaEventoInicio(sol.getFechaEventoDeseada());

        long duracionMillis = (long) (sol.getDuracionEstimadaHoras() * 3600000);
        contrato.setFechaEventoFin(new Timestamp(sol.getFechaEventoDeseada().getTime() + duracionMillis));

        contrato.setDireccionEvento("Ubicación ID: " + sol.getCiudadEventoId());
        contrato.setMontoTotal(cot.getMontoTotal());
        contrato.setMontoAdelantoRequerido(cot.getMontoTotal() * 0.40);
        contrato.setEstadoId(1);
        contrato.setFechaLimitePago(Timestamp.valueOf(LocalDateTime.now().plusDays(2)));

        contratacionRepository.save(contrato);
    }
}