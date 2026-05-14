package com.flexa.jiujitsu.service;

import com.flexa.jiujitsu.model.CheckIn;
import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.model.Waitlist;
import com.flexa.jiujitsu.repository.CheckInRepository;
import com.flexa.jiujitsu.repository.ClassSessionRepository;
import com.flexa.jiujitsu.repository.WaitlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class WaitlistService {

    private final WaitlistRepository waitlistRepository;
    private final CheckInRepository checkInRepository;   // apenas repositório, não serviço
    private final ClassSessionRepository classSessionRepository;

    public WaitlistService(WaitlistRepository waitlistRepository,
                           CheckInRepository checkInRepository,
                           ClassSessionRepository classSessionRepository) {
        this.waitlistRepository = waitlistRepository;
        this.checkInRepository = checkInRepository;
        this.classSessionRepository = classSessionRepository;
    }

    @Transactional
    public String entrarNaFila(User user, ClassSession session) {
        if (waitlistRepository.findByUserAndClassSession(user, session).isPresent()) {
            return "Você já está na lista de espera desta turma.";
        }

        long ocupadas = checkInRepository.countByClassSessionAndStatus(session, CheckIn.StatusCheckIn.CONFIRMED);
        if (ocupadas < session.getMaxCapacity()) {
            return "Ainda há vagas disponíveis. Faça o check-in diretamente.";
        }

        Waitlist w = new Waitlist(user, session);
        waitlistRepository.save(w);
        return "SUCESSO_FILA";
    }

    /**
     * Remove e retorna o primeiro usuário da fila da sessão, ou Optional.empty() se a fila estiver vazia.
     */
    @Transactional
    public Optional<User> removerPrimeiroDaFila(ClassSession session) {
        Optional<Waitlist> primeiro = waitlistRepository.findFirstByClassSessionOrderByCreatedAtAsc(session);
        if (primeiro.isPresent()) {
            User user = primeiro.get().getUser();
            waitlistRepository.delete(primeiro.get());
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public long contarFila(ClassSession session) {
        return waitlistRepository.findByClassSessionOrderByCreatedAtAsc(session).size();
    }

    public boolean estaNaFila(User user, ClassSession session) {
        return waitlistRepository.findByUserAndClassSession(user, session).isPresent();
    }
}