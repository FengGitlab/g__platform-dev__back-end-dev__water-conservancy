package lab.s2jh.aud.dao;

import lab.s2jh.core.audit.envers.ExtDefaultRevisionEntity;
import lab.s2jh.core.dao.jpa.BaseDao;
import org.springframework.stereotype.Repository;

@Repository
public interface RevisionEntityDao extends BaseDao<ExtDefaultRevisionEntity, Long> {

}
