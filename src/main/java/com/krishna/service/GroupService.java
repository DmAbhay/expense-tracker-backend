package com.krishna.service;

import com.krishna.entity.Group;
import com.krishna.repository.GroupRepository;
import com.krishna.util.UniqueIdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UniqueIdService uniqueIdService;

    @Autowired
    private NamedParameterJdbcTemplate jdbcTemplate;

    public Group addGroup(Group group){
        String groupCode = null;
        if(group.getGroupCode() == null){
            groupCode = uniqueIdService.generateUniqueId("EXPMNGMT", 6);
            group.setGroupCode(groupCode);
        }

        return groupRepository.save(group);
    }

    public Group joinExistingGroup(Group group){
        Group existingGroup = getGroupByGroupCode(group.getGroupCode());
        existingGroup.setEmail(group.getEmail());
        return groupRepository.save(existingGroup);
    }

    public List<Group> getAllGroupsByEmail(String email){
        return groupRepository.findAllByEmail(email);
    }

    public Group getGroupByGroupCode(String groupCode) {
        String sql = "SELECT * FROM GroupTable WHERE groupCode = :groupCode LIMIT 1";

        Map<String, Object> params = Collections.singletonMap("groupCode", groupCode);

        try {
            return jdbcTemplate.queryForObject(sql, params, new BeanPropertyRowMapper<>(Group.class));
        } catch (EmptyResultDataAccessException e) {
            return null; // or Optional.empty()
        }
    }



}
