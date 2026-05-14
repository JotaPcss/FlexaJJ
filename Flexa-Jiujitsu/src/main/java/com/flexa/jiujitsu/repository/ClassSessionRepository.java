package com.flexa.jiujitsu.repository;

import com.flexa.jiujitsu.model.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {
    List<ClassSession> findBySessionDateAndStatus(LocalDate sessionDate, ClassSession.StatusSession status);
    Optional<ClassSession> findBySessionDateAndStartTime(LocalDate sessionDate, java.time.LocalTime startTime);
    List<ClassSession> findBySessionDateBetween(LocalDate start, LocalDate end);
}