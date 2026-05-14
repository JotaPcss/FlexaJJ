package com.flexa.jiujitsu.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.flexa.jiujitsu.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // Busca por email (usado no login e validação)
    Optional<User> findByEmail(String email);

    // Verifica se um email já existe no banco
    boolean existsByEmail(String email);
    
    long countByActiveTrue();
    
    
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.primeiroNome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
            "LOWER(u.ultimoNome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :termo, '%'))")
     List<User> buscarPorTermo(@Param("termo") String termo);
 }

