package com.example.hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

@Component
public class SqlQueryRecorder implements StatementInspector, HibernatePropertiesCustomizer {

    private static final ThreadLocal<List<String>> RECORDED_QUERIES = new ThreadLocal<>();

    public void startRecording() {
        RECORDED_QUERIES.set(new ArrayList<>());
    }

    public List<String> stopRecording() {
        List<String> queries = RECORDED_QUERIES.get();
        RECORDED_QUERIES.remove();
        return queries != null ? List.copyOf(queries) : List.of();
    }

    @Override
    public String inspect(String sql) {
        List<String> queries = RECORDED_QUERIES.get();
        if (queries != null) {
            queries.add((queries.size() + 1) + ": " + sql);
        }
        return sql;
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(AvailableSettings.STATEMENT_INSPECTOR, this);
    }
}
