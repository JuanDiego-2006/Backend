package org.example.service;

import org.example.models.CatalogoItem;
import org.example.models.Ciudad;
import org.example.repository.CatalogoRepository;

import java.sql.SQLException;
import java.util.List;

public class CatalogoService {
    private final CatalogoRepository catalogoRepository;

    public CatalogoService(CatalogoRepository catalogoRepository) {
        this.catalogoRepository = catalogoRepository;
    }

    public List<CatalogoItem> getUserTypes() throws SQLException { return catalogoRepository.getUserTypes(); }
    public List<CatalogoItem> getGenres() throws SQLException { return catalogoRepository.getGenres(); }
    public List<Ciudad> getCities() throws SQLException { return catalogoRepository.getCities(); }
    public List<CatalogoItem> getContractStatuses() throws SQLException { return catalogoRepository.getContractStatuses(); }
    public List<CatalogoItem> getQuoteStatuses() throws SQLException { return catalogoRepository.getQuoteStatuses(); }
}