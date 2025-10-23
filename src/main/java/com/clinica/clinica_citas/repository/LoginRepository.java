package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoginRepository extends JpaRepository<Login, String> {

    Login findByNumeroDocumento(String numeroDocumento);
}


