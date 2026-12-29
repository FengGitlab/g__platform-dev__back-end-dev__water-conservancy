package lab.s2jh.orbita.lsqs.dao;

import lab.s2jh.core.dao.jpa.BaseDao;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoredImageDao extends BaseDao<StoredImage, Long> {

    List<StoredImage> findAllByLayerCategory_IdAndDisabledOrderBySortAsc(Long categoryId, Boolean disabled);

}