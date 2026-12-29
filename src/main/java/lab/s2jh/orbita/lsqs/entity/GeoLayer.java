package lab.s2jh.orbita.lsqs.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.entity.BaseNativeEntity;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

@MetaData("图层")
@Getter
@Setter
@Entity
@Table(name = "lsqs_geo_layer")
public class GeoLayer extends BaseNativeEntity {

    @MetaData(value = "工作空间", comments = "")
    @JsonView(JsonViews.Public.class)
    private String workspace;

    @MetaData(value = "图层名", comments = "")
    @JsonView(JsonViews.Public.class)
    @Column(nullable = false)
    private String layerName;

    @MetaData(value = "dbf映射", comments = "")
    @JsonView(JsonViews.Admin.class)
    private String dbfMappingStore;

    @Transient
    @JsonView(JsonViews.Public.class)
    public JSONArray getDbfHeaderMappings() {
        return JSONObject.parseArray(dbfMappingStore);
    }

}
