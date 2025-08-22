package com.krishna.repository;

import com.krishna.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    List<Group> findAllByEmail(String email);
    //Optional<Group> findByGroupCode(String groupCode);

}
