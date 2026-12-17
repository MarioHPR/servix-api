package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.CustoServicoEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustoServicoRepository extends JpaRepository<CustoServicoEntity, Long> {
    List<CustoServicoEntity> findByServicoContainingIgnoreCase(String servico, Sort sort);
}
