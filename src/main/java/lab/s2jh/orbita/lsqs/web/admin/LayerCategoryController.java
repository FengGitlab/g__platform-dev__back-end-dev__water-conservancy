package lab.s2jh.orbita.lsqs.web.admin;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MenuData;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.pagination.GroupPropertyFilter;
import lab.s2jh.core.pagination.PropertyFilter;
import lab.s2jh.core.service.BaseService;
import lab.s2jh.core.web.BaseController;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.core.web.view.OperationResult;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;
import lab.s2jh.orbita.lsqs.service.LayerCategoryService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@MetaData("图层分类管理")
@Controller
@RequestMapping(value = "/admin/lsqs/layer-category")
public class LayerCategoryController extends BaseController<LayerCategory, Long> {

    @Autowired
    private LayerCategoryService layerCategoryService;

    @Override
    protected BaseService<LayerCategory, Long> getEntityService() {
        return layerCategoryService;
    }

    @ModelAttribute
    public void prepareModel(
            HttpServletRequest request,
            Model model,
            @RequestParam(value = "id", required = false) Long id) {
        super.initPrepareModel(request, model, id);
    }

    @Override
    protected void appendFilterProperty(GroupPropertyFilter groupPropertyFilter) {
        if (groupPropertyFilter.isEmptySearch()) {
            groupPropertyFilter.forceAnd(new PropertyFilter(PropertyFilter.MatchType.NU, "parent", true));
        }
        super.appendFilterProperty(groupPropertyFilter);
    }

    @MenuData("绿水青山:图层分类")
    @RequiresPermissions("绿水青山:图层分类")
    @RequestMapping(value = "", method = RequestMethod.GET)
    public String index(Model model) {
        return "admin/lsqs/layerCategory-index";
    }

    @RequiresPermissions("绿水青山:图层分类")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @ResponseBody
    @JsonView(JsonViews.Admin.class)
    public Page<LayerCategory> findByPage(HttpServletRequest request) {
        return super.findByPage(LayerCategory.class, request);
    }

    @RequiresPermissions("绿水青山:图层分类")
    @RequestMapping(value = "/edit", method = RequestMethod.GET)
    public String editShow(Model model) {
        return "admin/lsqs/layerCategory-inputBasic";
    }

    @RequiresPermissions("绿水青山:图层分类")
    @RequestMapping(value = "/edit", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult editSave(@ModelAttribute("entity") LayerCategory entity, Model model) {
        return super.editSave(entity);
    }

    @RequiresPermissions("绿水青山:图层分类")
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    @ResponseBody
    public OperationResult delete(@RequestParam("ids") Long... ids) {
        return super.delete(ids);
    }

}