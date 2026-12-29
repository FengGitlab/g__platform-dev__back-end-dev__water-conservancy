package lab.s2jh.orbita.lsqs.dao;

import lab.s2jh.core.dao.jpa.BaseDao;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LayerCategoryDao extends BaseDao<LayerCategory, Long> {

    List<LayerCategory> findAllByParentIsNullOrderBySortAsc();

    List<LayerCategory> findAllByParentIsNullAndDisabledOrderBySortAsc(Boolean disabled);

    LayerCategory findFirstByLabel(String label);

}