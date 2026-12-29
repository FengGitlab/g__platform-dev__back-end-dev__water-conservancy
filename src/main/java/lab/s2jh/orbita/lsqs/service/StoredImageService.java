package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.orbita.lsqs.dao.StoredImageDao;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StoredImageService extends BaseService<StoredImage, Long> {

    @Autowired
    private StoredImageDao storedImageDao;

    @Override
    protected StoredImageDao getEntityDao() {
        return storedImageDao;
    }

    public List<StoredImage> findAllByCategoryId(Long categoryId) {
        return getEntityDao().findAllByLayerCategory_IdAndDisabledOrderBySortAsc(categoryId, false);
    }

}
