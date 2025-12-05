package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.CatalogoItem;
import org.example.models.Ciudad;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CatalogoRepository {

    private List<CatalogoItem> getGenericCatalog(String query, String idCol) throws SQLException {
        List<CatalogoItem> items = new ArrayList<>();
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                items.add(new CatalogoItem(rs.getInt(idCol), rs.getString("nombre")));
            }
        }
        return items;
    }

    public List<CatalogoItem> getUserTypes() throws SQLException {
        return getGenericCatalog("SELECT * FROM CAT_TIPOS_USUARIO", "tipo_usuario_id");
    }

    public List<CatalogoItem> getGenres() throws SQLException {
        return getGenericCatalog("SELECT * FROM CAT_GENEROS_MUSICALES", "genero_id");
    }

    public List<CatalogoItem> getContractStatuses() throws SQLException {
        return getGenericCatalog("SELECT * FROM CAT_ESTADOS_CONTRATACION", "estado_id");
    }

    public List<CatalogoItem> getQuoteStatuses() throws SQLException {
        return getGenericCatalog("SELECT * FROM CAT_ESTADOS_COTIZACION", "estado_id");
    }

    public List<Ciudad> getCities() throws SQLException {
        List<Ciudad> cities = new ArrayList<>();
        String query = "SELECT * FROM CAT_CIUDADES";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Ciudad c = new Ciudad();
                c.setCiudadId(rs.getInt("ciudad_id"));
                c.setNombre(rs.getString("nombre"));
                c.setEstadoOProvincia(rs.getString("estado_o_provincia"));
                c.setPais(rs.getString("pais"));
                cities.add(c);
            }
        }
        return cities;
    }
}