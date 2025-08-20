package com.tejas.manager.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.tejas.manager.entity.*;


@Repository
public interface AddressPoolRepository extends JpaRepository<AddressPool, Long> {

    List<AddressPool> findByAgent(Agent agent);

}
