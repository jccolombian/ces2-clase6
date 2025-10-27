package com.ces2.clase6.repositories;

import com.ces2.clase6.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

import java.util.List;

public interface RoleRepositorio  extends JpaRepository<Role, Integer> {

    @Query("SELECT r.nombre FROM Role r")
    List<String> findAllRoleNames();

}
