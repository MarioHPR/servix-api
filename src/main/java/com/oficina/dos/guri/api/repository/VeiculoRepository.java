package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.VeiculoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VeiculoRepository extends JpaRepository<VeiculoEntity, Long> {
    List<VeiculoEntity> findAllByClientId(Long idCliente);
}
