package org.example.service;

import org.example.models.BloqueoAgenda;
import org.example.models.Contratacion;
import org.example.models.Cotizacion;
import org.example.repository.BloqueoAgendaRepository;
import org.example.repository.ContratacionRepository;
import org.example.repository.CotizacionRepository;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

public class ContratacionService {

    private final ContratacionRepository contratacionRepo;
    private final BloqueoAgendaRepository bloqueoRepo;
    private final CotizacionRepository cotizacionRepo;

    public ContratacionService(ContratacionRepository contratacionRepo, BloqueoAgendaRepository bloqueoRepo, CotizacionRepository cotizacionRepo) {
        this.contratacionRepo = contratacionRepo;
        this.bloqueoRepo = bloqueoRepo;
        this.cotizacionRepo = cotizacionRepo;
    }

    public List<Contratacion> getContracts(int userId, int tipoUsuario) throws SQLException {
        return contratacionRepo.findByUserId(userId, tipoUsuario);
    }

    public void confirmPayment(int contratacionId, String referenciaPago) throws SQLException {
        Contratacion contrato = contratacionRepo.findById(contratacionId);
        if (contrato == null) throw new IllegalArgumentException("Contrato no encontrado");

        if (contrato.getEstadoId() != 1) {
            throw new IllegalStateException("El contrato no está pendiente de pago");
        }

        if ("CONFIRMADO_POR_MUSICO".equals(referenciaPago)) {
            referenciaPago = "CONFIRMADO_MANUAL_ID" + contratacionId + "_" + System.currentTimeMillis();
        }

        contratacionRepo.confirmPayment(contratacionId, referenciaPago, Timestamp.from(Instant.now()));
    }

    public void registrarPagoCliente(int contratacionId, String referenciaPago) throws SQLException {
        Contratacion contrato = contratacionRepo.findById(contratacionId);
        if (contrato == null) throw new IllegalArgumentException("Contrato no encontrado");

        String query = "UPDATE CONTRATACION SET referencia_pago = ? WHERE contratacion_id = ?";

        try (java.sql.Connection conn = org.example.DBConfig.DBConfig.getDataSource().getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, referenciaPago);
            stmt.setInt(2, contratacionId);
            stmt.executeUpdate();
        }
    }

    public java.util.Map<String, Object> getContratoDetalle(int id) throws SQLException {
        return contratacionRepo.getContratoDetalle(id);
    }
}