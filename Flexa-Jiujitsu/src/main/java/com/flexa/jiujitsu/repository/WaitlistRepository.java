package com.flexa.jiujitsu.repository;

import com.flexa.jiujitsu.model.Waitlist;
import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {
    Optional<Waitlist> findByUserAndClassSession(User user, ClassSession classSession);
    List<Waitlist> findByClassSessionOrderByCreatedAtAsc(ClassSession classSession);
    Optional<Waitlist> findFirstByClassSessionOrderByCreatedAtAsc(ClassSession classSession);
    void deleteByUserAndClassSession(User user, ClassSession classSession);
}