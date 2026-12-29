<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<div class="row search-form-default">
    <div class="col-md-12">
        <form method="get" class="form-inline form-validation form-search form-search-init control-label-sm"
              data-grid-search="#grid-lsqs-layer-category-index">
            <div class="form-group">
                <div class="controls controls-clearfix">
                    <input type="text" name="search['CN_']" class="form-control input-xlarge" placeholder="...">
                </div>
            </div>
            <div class="form-group search-group-btn">
                <button class="btn green" type="submmit">
                    <i class="m-icon-swapright m-icon-white"></i>&nbsp; 查&nbsp;询
                </button>
                <button class="btn default" type="reset">
                    <i class="fa fa-undo"></i>&nbsp; 重&nbsp;置
                </button>
            </div>
        </form>
    </div>
</div>
<div class="row">
    <div class="col-md-12">
        <table id="grid-lsqs-layer-category-index"></table>
    </div>
</div>

<script type="text/javascript">
    $(function () {
        $("#grid-lsqs-layer-category-index").data("gridOptions", {
            url: WEB_ROOT + '/admin/lsqs/layer-category/list',
            colModel: [{
                label: '流水号',
                name: 'id',
                hidden: true
            }, {
                label: '标题',
                name: 'label',
                width: 200,
                align: 'center',
                editable: true
            }, {
                label: '排序号',
                name: 'sort',
                width: 100,
                align: 'center',
                search: false,
                editable: true
            }, {
                label: '禁用标识',
                name: 'disabled',
                formatter: 'checkbox',
                editable: true
            }],
            multiselect : true,
            subGrid: true,
            gridDnD: true,
            subGridRowExpanded: function (subgrid_id, row_id) {
                Grid.initRecursiveSubGrid(subgrid_id, row_id, "parent.id");
            },
            editurl: WEB_ROOT + '/admin/lsqs/layer-category/edit',
            editrulesurl: WEB_ROOT + '/admin/util/validate?clazz=${clazz}',
            delurl: WEB_ROOT + '/admin/lsqs/layer-category/delete',
            // fullediturl : WEB_ROOT + '/admin/lsqs/layer-category/edit',
        });
    });
</script>
</body>
</html>
