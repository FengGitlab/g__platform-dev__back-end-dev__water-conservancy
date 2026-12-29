package lab.s2jh.orbita.lsqs.web.rest;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("layer-category")
public class LayerCategoryRestController {

    @Autowired
    private LayerCategoryService layerCategoryService;

    @JsonView({JsonViews.Public.class})
    @GetMapping("menu")
    public OperationResult option() {
        return OperationResult.buildSuccessResult(
                OptionTree.getChildrenJson(layerCategoryService.getEnabledOptionTree())
        );
    }

}
