package com.university.service.impl;

import com.university.dao.CampusDAO;
import com.university.dao.impl.CampusDAOImpl;
import com.university.model.Campus;
import com.university.service.CampusService;

import java.util.List;
import java.util.Optional;

public class CampusServiceImpl implements CampusService {

    private final CampusDAO campusDAO = new CampusDAOImpl();

    @Override
    public Long createCampus(Campus campus) { return campusDAO.insert(campus); }
    @Override
    public void updateCampus(Campus campus) { campusDAO.update(campus); }
    @Override
    public void deleteCampus(Long campusId, Long deletedBy) { campusDAO.softDelete(campusId, deletedBy); }
    @Override
    public Optional<Campus> getCampusById(Long campusId) { return campusDAO.findById(campusId); }
    @Override
    public List<Campus> getAllCampuses(int page, int pageSize) { return campusDAO.findAll(page, pageSize); }
    @Override
    public long countAll() { return campusDAO.countAll(); }
    @Override
    public List<Campus> searchCampuses(String keyword, int page, int pageSize) { return campusDAO.search(keyword, page, pageSize); }
    @Override
    public void setActiveStatus(Long campusId, boolean active) { campusDAO.setActiveStatus(campusId, active); }
@Override
public List<Campus> getAllCampuses() {
    return campusDAO.findAll();   // uses the non‑paginated DAO method
}

@Override
public boolean existsById(Long id) {
    return campusDAO.findById(id).isPresent();
}





}