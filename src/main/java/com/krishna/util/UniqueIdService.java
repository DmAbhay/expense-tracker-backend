package com.krishna.util;


import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UniqueIdService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public String generateUniqueId(String code, int padding) {
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);

        // Insert/update
        String insertSql = """
        INSERT INTO code_tracker (code, serial_no)
        VALUES (:code, 1)
        ON DUPLICATE KEY UPDATE serial_no = serial_no + 1
    """;
        jdbcTemplate.update(insertSql, params);

        // Build query with padding
        String selectSql = String.format("""
        SELECT CONCAT(:code, YEAR(CURDATE()), LPAD(serial_no, %d, '0')) AS unique_id
        FROM code_tracker
        WHERE code = :code
    """, padding);

        return jdbcTemplate.queryForObject(selectSql, params, String.class);
    }

}

