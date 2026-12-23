package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.ItemServicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemServicoRepository extends JpaRepository<ItemServicoEntity, Long> {
    List<ItemServicoEntity> findAllByIdServico(Long idServico);

    void deleteAllByIdServico(Long idServico);
}
