package com.oficina.dos.guri.api.repository;

import com.oficina.dos.guri.api.model.AgendaServicosEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgendaServicoRepository extends JpaRepository<AgendaServicosEntity, Long> {
    List<AgendaServicosEntity> findByDataHoraBetween(LocalDateTime localDateTime, LocalDateTime localDateTime1);

    Optional<AgendaServicosEntity> findByIdServico(Long id);
}
