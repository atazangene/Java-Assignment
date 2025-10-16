package com.barnabus.mesh.policyaudit.audit;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final NamedParameterJdbcTemplate jdbc;
    private final HashChainService hashChainService = new HashChainService();

    public AuditService(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void append(String subject, String action, String resource, String decision, String reason, String correlationId) {
        String prev = jdbc.query("select hash from audit_log order by id desc limit 1", rs -> rs.next() ? rs.getString(1) : null);
        String payload = subject + "|" + action + "|" + resource + "|" + decision + "|" + reason + "|" + correlationId;
        String hash = hashChainService.nextHash(prev, payload);
        jdbc.update("insert into audit_log(subject, action, resource, decision, reason, correlation_id, prev_hash, hash) values (:s,:a,:r,:d,:re,:c,:p,:h)",
                new MapSqlParameterSource()
                        .addValue("s", subject)
                        .addValue("a", action)
                        .addValue("r", resource)
                        .addValue("d", decision)
                        .addValue("re", reason)
                        .addValue("c", correlationId)
                        .addValue("p", prev)
                        .addValue("h", hash));
    }
}


