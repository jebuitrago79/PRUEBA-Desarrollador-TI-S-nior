package com.seguros.polizas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.seguros.polizas.domain.Riesgo;

public interface RiesgoRepository extends JpaRepository<Riesgo, Long> {
}
