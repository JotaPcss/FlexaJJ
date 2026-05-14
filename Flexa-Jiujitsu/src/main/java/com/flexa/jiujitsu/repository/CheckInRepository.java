package com.flexa.jiujitsu.repository;

import com.flexa.jiujitsu.model.CheckIn;

import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    // Busca check-in de um usuário em uma sessão específica
    Optional<CheckIn> findByUserAndClassSession(User user, ClassSession classSession);

    // Conta check-ins confirmados em uma sessão (para o limite de vagas)
    long countByClassSessionAndStatus(ClassSession classSession, CheckIn.StatusCheckIn status);

    // Todos os check-ins de um usuário (histórico)
    List<CheckIn> findByUserOrderByCheckedInAtDesc(User user);

    // Check-ins confirmados de um usuário para uma data
    @Query("SELECT ci FROM CheckIn ci WHERE ci.user = :user AND ci.classSession.sessionDate = :data AND ci.status = 'CONFIRMED'")
    List<CheckIn> findConfirmedByUserAndDate(@Param("user") User user, @Param("data") LocalDate data);

    // Verifica se usuário já tem check-in confirmado no mesmo horário
    @Query("SELECT ci FROM CheckIn ci WHERE ci.user = :user AND ci.classSession.sessionDate = :data AND ci.classSession.startTime = :hora AND ci.status = 'CONFIRMED'")
    List<CheckIn> findOverlapCheckIn(@Param("user") User user, @Param("data") LocalDate data, @Param("hora") LocalTime hora);
    
    @Query("SELECT ci FROM CheckIn ci JOIN FETCH ci.user JOIN FETCH ci.classSession " +
    	       "WHERE ci.status = 'CONFIRMED' ORDER BY ci.checkedInAt DESC")
    	List<CheckIn> findUltimosConfirmados(Pageable pageable);
    
    List<CheckIn> findTop10ByClassSessionAndStatusOrderByCheckedInAtDesc(ClassSession classSession, CheckIn.StatusCheckIn status);

    // Busca os últimos N check-ins confirmados de uma sessão específica
    @Query("SELECT ci.user.primeiroNome, ci.user.ultimoNome FROM CheckIn ci " +
           "WHERE ci.classSession.id = :sessionId AND ci.status = 'CONFIRMED' " +
           "ORDER BY ci.checkedInAt DESC")
    List<Object[]> findUltimosUsuariosPorSessao(@Param("sessionId") Long sessionId, Pageable pageable);
    
    long countByClassSessionSessionDateAndStatus(LocalDate date, CheckIn.StatusCheckIn status);

    @Query("SELECT ci.classSession.className, COUNT(ci) FROM CheckIn ci " +
           "WHERE ci.classSession.sessionDate BETWEEN :inicio AND :fim " +
           "AND ci.status = 'CONFIRMED' " +
           "GROUP BY ci.classSession.className ORDER BY ci.classSession.className")
    List<Object[]> countByClassSessionClassNameAndSessionDateBetween(
           @Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);
}