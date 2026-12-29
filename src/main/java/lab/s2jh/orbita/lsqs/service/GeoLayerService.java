package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.GeoLayerDao;
import lab.s2jh.orbita.lsqs.entity.GeoLayer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GeoLayerService extends BaseService<GeoLayer, Long> {

    @Autowired
    private GeoLayerDao geoLayerDao;

    @Override
    protected GeoLayerDao getEntityDao() {
        return geoLayerDao;
    }
}
