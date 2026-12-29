package lab.s2jh.orbita.lsqs.service;

import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.orbita.lsqs.dao.LayerCategoryDao;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LayerCategoryService extends BaseService<LayerCategory, Long> {

    @Autowired
    private LayerCategoryDao layerCategoryDao;

    @Override
    protected LayerCategoryDao getEntityDao() {
        return layerCategoryDao;
    }

    public OptionTree getOptionTree() {
        List<LayerCategory> layerCategories = getEntityDao().findAllByParentIsNullOrderBySortAsc();
        OptionTree root = new OptionTree("root", null);
        buildOptionTree(layerCategories, root);
        return root;
    }

    public OptionTree getEnabledOptionTree() {
        List<LayerCategory> layerCategories = getEntityDao().findAllByParentIsNullAndDisabledOrderBySortAsc(false);
        OptionTree root = new OptionTree("root", null);
        buildOptionTree(layerCategories, root);
        return root;
    }

    private void buildOptionTree(List<LayerCategory> layerCategories, OptionTree root) {
        for (LayerCategory layerCategory : layerCategories) {
            OptionTree newRoot = root.child(layerCategory.getLabel(), layerCategory.getId());
            if (CollectionUtils.isNotEmpty(layerCategory.getChildren())) {
                buildOptionTree(layerCategory.getChildren(), newRoot);
            }
        }
    }

    public LayerCategory findFirstByLabel(String label) {
        return getEntityDao().findFirstByLabel(label);
    }

}
