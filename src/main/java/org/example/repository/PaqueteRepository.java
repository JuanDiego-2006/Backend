    package org.example.repository;

    import org.example.DBConfig.DBConfig;
    import org.example.models.Paquete;

    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.util.ArrayList;
    import java.util.List;

    public class PaqueteRepository {
        public void save(Paquete paquete) throws SQLException {
            String query = "INSERT INTO PAQUETE (musico_id, nombre_paquete, descripcion, duracion_horas, precio_base, elementos_incluidos, activo) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, paquete.getMusicoId());
                stmt.setString(2, paquete.getNombrePaquete());
                stmt.setString(3, paquete.getDescripcion());
                stmt.setDouble(4, paquete.getDuracionHoras());
                stmt.setDouble(5, paquete.getPrecioBase());
                stmt.setString(6, paquete.getElementosIncluidos());
                stmt.setBoolean(7, paquete.isActivo());
                stmt.executeUpdate();
            }
        }

        public void update(Paquete paquete) throws SQLException {
            String query = "UPDATE PAQUETE SET nombre_paquete = ?, descripcion = ?, duracion_horas = ?, precio_base = ?, elementos_incluidos = ?, activo = ? WHERE paquete_id = ?";
            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, paquete.getNombrePaquete());
                stmt.setString(2, paquete.getDescripcion());
                stmt.setDouble(3, paquete.getDuracionHoras());
                stmt.setDouble(4, paquete.getPrecioBase());
                stmt.setString(5, paquete.getElementosIncluidos());
                stmt.setBoolean(6, paquete.isActivo());
                stmt.setInt(7, paquete.getPaqueteId());
                stmt.executeUpdate();
            }
        }

        public void delete(int paqueteId) throws SQLException {
            String query = "DELETE FROM PAQUETE WHERE paquete_id = ?";
            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, paqueteId);
                stmt.executeUpdate();
            }
        }

        public Paquete findById(int paqueteId) throws SQLException {
            String query = "SELECT * FROM PAQUETE WHERE paquete_id = ?";
            Paquete paquete = null;
            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, paqueteId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        paquete = mapResultSetToPaquete(rs);
                    }
                }
            }
            return paquete;
        }

        public List<Paquete> findByMusicoId(int musicoId) throws SQLException {
            List<Paquete> paquetes = new ArrayList<>();
            String query = "SELECT * FROM PAQUETE WHERE musico_id = ? AND activo = true";
            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, musicoId);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        paquetes.add(mapResultSetToPaquete(rs));
                    }
                }
            }
            return paquetes;
        }

        public List<Paquete> findByDescription(String keyword) throws SQLException {
            List<Paquete> paquetes = new ArrayList<>();
            String query = "SELECT * FROM PAQUETE WHERE descripcion LIKE ? AND activo = true";

            try (Connection conn = DBConfig.getDataSource().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setString(1, "%" + keyword + "%");

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        paquetes.add(mapResultSetToPaquete(rs));
                    }
                }
            }
            return paquetes;
        }

        private Paquete mapResultSetToPaquete(ResultSet rs) throws SQLException {
            Paquete p = new Paquete();
            p.setPaqueteId(rs.getInt("paquete_id"));
            p.setMusicoId(rs.getInt("musico_id"));
            p.setNombrePaquete(rs.getString("nombre_paquete"));
            p.setDescripcion(rs.getString("descripcion"));
            p.setDuracionHoras(rs.getDouble("duracion_horas"));
            p.setPrecioBase(rs.getDouble("precio_base"));
            p.setElementosIncluidos(rs.getString("elementos_incluidos"));
            p.setActivo(rs.getBoolean("activo"));
            return p;
        }
    }