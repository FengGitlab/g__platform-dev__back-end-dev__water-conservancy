package lab.s2jh.orbita.lsqs.web.admin;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.OptionTree;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import lab.s2jh.orbita.lsqs.entity.StoredImage;
import lab.s2jh.orbita.lsqs.service.GeoLayerService;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;
import lab.s2jh.orbita.lsqs.service.StoredImageService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@MetaData("影像存储管理")
@Controller
@RequestMapping(value = "/admin/lsqs/stored-image")
public class StoredImageController extends BaseController<StoredImage, Long> {

    @Autowired
    private StoredImageService storedImageService;

    @Autowired
    private LayerCategoryService layerCategoryService;

    @Autowired
    private GeoLayerService geoLayerService;

    @Override
    protected StoredImageService getEntityService() {
        return storedImageService;
    }

    @ModelAttribute
    public void prepareModel(
            HttpServletRequest request,
            Model model,
            @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }

    @MenuData("绿水青山:影像存储")
    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/storedImage-index";
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<StoredImage> findByPage(HttpServletRequest request) {
        return super.findByPage(StoredImage.class, request);
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(@ModelAttribute("entity") StoredImage entity, Model model) {
        model.addAttribute("layerCategories", JSONObject.toJSONString(OptionTree.getChildrenJson(layerCategoryService.getOptionTree())));
        return "admin/lsqs/storedImage-inputBasic";
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(
            @ModelAttribute("entity") StoredImage entity,
            @RequestParam(required = false) Long categoryId
    ) {
        if (categoryId != null) {
            LayerCategory layerCategory = layerCategoryService.findOne(categoryId);
            entity.setLayerCategory(layerCategory);
        } else {
            entity.setLayerCategory(null);
        }
        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:影像存储")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }

}