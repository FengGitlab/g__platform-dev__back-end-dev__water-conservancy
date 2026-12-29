package lab.s2jh.core.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.*;

@Getter
@Setter
public class OptionTree implements Serializable {

    private static final long serialVersionUID = 6395057422746443829L;

    private String label;

    private Object value;

    private LinkedHashSet<OptionTree> children;

    public OptionTree(String label, Object value) {
        this.label = label;
        this.value = value;
    }

    public static List<Map<String, Object>> getChildrenJson(OptionTree tree) {
        Set<OptionTree> children = tree.getChildren();
        if (CollectionUtils.isEmpty(children)) {
            return null;
        }

        List<Map<String, Object>> childList = Lists.newArrayList();
        for (OptionTree child : children) {
            Map<String, Object> childMap = Maps.newLinkedHashMap();
            childMap.put("label", child.getLabel());
            if (child.getValue() != null) {
                childMap.put("value", child.getValue());
            }
            List<Map<String, Object>> childChildrenJson = getChildrenJson(child);
            if (CollectionUtils.isNotEmpty(childChildrenJson)) {
                childMap.put("children", childChildrenJson);
            }
            childList.add(childMap);
        }

        return childList;
    }

    public OptionTree child(String label, Object value) {
        if (StringUtils.isEmpty(label)) {
            return null;
        }
        OptionTree child = null;
        if (CollectionUtils.isNotEmpty(children)) {
            Optional<OptionTree> optional = children.parallelStream().filter(c -> c.getLabel().equals(label)).findAny();
            if (optional.isPresent()) {
                child = optional.get();
            }
        }
        if (child == null) {
            if (CollectionUtils.isEmpty(children)) {
                children = Sets.newLinkedHashSet();
            }
            child = new OptionTree(label, value);
            children.add(child);
        }
        return child;
    }

}
