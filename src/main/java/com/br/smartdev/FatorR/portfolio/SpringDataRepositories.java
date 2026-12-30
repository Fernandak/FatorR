package com.br.smartdev.FatorR.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ClientJpaRepository extends JpaRepository<ClientEntity, UUID> {
}

interface AssessmentHistoryJpaRepository extends JpaRepository<AssessmentHistoryEntity, UUID> {

    List<AssessmentHistoryEntity> findByClientIdOrderByAssessedAtDesc(UUID clientId);
}
