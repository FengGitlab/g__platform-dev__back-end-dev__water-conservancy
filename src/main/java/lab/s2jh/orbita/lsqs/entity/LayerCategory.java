package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.List;

@MetaData("图层分类")
@Getter
@Setter
@Entity
@Table(name = "lsqs_layer_category")
public class LayerCategory extends BaseNativeEntity {

    @MetaData(value = "标题", comments = "")
    @JsonView({JsonViews.Public.class})
    @Column(nullable = false, length = 64)
    private String label;

    @MetaData(value = "排序号", comments = "")
    @JsonView({JsonViews.Public.class})
    private Double sort = 999.0;

    @MetaData(value = "父节点")
    @ManyToOne(cascade = CascadeType.DETACH)
    @JoinColumn(name = "parent_id")
    private LayerCategory parent;

    @MetaData(value = "子节点集合")
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    @OrderBy("sort asc")
    @JsonIgnore
    private List<LayerCategory> children;

    @MetaData("禁用标识")
    @JsonView({JsonViews.Admin.class})
    private Boolean disabled = false;

}
