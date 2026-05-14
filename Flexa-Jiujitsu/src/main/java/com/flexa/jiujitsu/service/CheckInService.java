package com.flexa.jiujitsu.service;

import com.flexa.jiujitsu.model.CheckIn;
import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.User;
import com.flexa.jiujitsu.repository.CheckInRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final WaitlistService waitlistService;

    public CheckInService(CheckInRepository checkInRepository, WaitlistService waitlistService) {
        this.checkInRepository = checkInRepository;
        this.waitlistService = waitlistService;
    }

    @Transactional
    public String fazerCheckIn(User user, ClassSession session) {
        if (session.getStatus() == ClassSession.StatusSession.CANCELED) {
            return "Esta aula foi cancelada.";
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime inicioAula = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (agora.isAfter(inicioAula)) {
            return "Não é possível fazer check-in em uma aula que já começou.";
        }

        Optional<CheckIn> existente = checkInRepository.findByUserAndClassSession(user, session);
        if (existente.isPresent() && existente.get().getStatus() == CheckIn.StatusCheckIn.CONFIRMED) {
            return "Você já está inscrito nesta aula.";
        }

        long vagasOcupadas = checkInRepository.countByClassSessionAndStatus(session, CheckIn.StatusCheckIn.CONFIRMED);
        if (vagasOcupadas >= session.getMaxCapacity()) {
            return "Turma lotada! Não há vagas disponíveis.";
        }

        List<CheckIn> sobreposicao = checkInRepository.findOverlapCheckIn(
                user, session.getSessionDate(), session.getStartTime());
        if (!sobreposicao.isEmpty()) {
            return "Você já está inscrito em outra turma neste mesmo horário.";
        }

        if (existente.isPresent() && existente.get().getStatus() == CheckIn.StatusCheckIn.CANCELED) {
            CheckIn ci = existente.get();
            ci.setStatus(CheckIn.StatusCheckIn.CONFIRMED);
            ci.setCanceledAt(null);
            checkInRepository.save(ci);
        } else {
            CheckIn novo = new CheckIn(user, session);
            checkInRepository.save(novo);
        }

        return "SUCESSO";
    }

    public List<CheckIn> listarTodos(User user) {
        return checkInRepository.findByUserOrderByCheckedInAtDesc(user);
    }

    @Transactional
    public String cancelarCheckIn(User user, ClassSession session) {
        Optional<CheckIn> existente = checkInRepository.findByUserAndClassSession(user, session);

        if (existente.isEmpty() || existente.get().getStatus() != CheckIn.StatusCheckIn.CONFIRMED) {
            return "Você não possui check-in ativo para esta aula.";
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime inicioAula = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
        if (agora.isAfter(inicioAula)) {
            return "Não é possível cancelar após o início da aula.";
        }

        CheckIn ci = existente.get();
        ci.setStatus(CheckIn.StatusCheckIn.CANCELED);
        ci.setCanceledAt(LocalDateTime.now());
        checkInRepository.save(ci);

        // Promove o primeiro da fila, se houver
        waitlistService.removerPrimeiroDaFila(session).ifPresent(proximo -> {
            fazerCheckIn(proximo, session);
        });

        return "SUCESSO";
    }

    public long contarVagasOcupadas(ClassSession session) {
        return checkInRepository.countByClassSessionAndStatus(session, CheckIn.StatusCheckIn.CONFIRMED);
    }

    public boolean possuiCheckInAtivo(User user, ClassSession session) {
        Optional<CheckIn> ci = checkInRepository.findByUserAndClassSession(user, session);
        return ci.isPresent() && ci.get().getStatus() == CheckIn.StatusCheckIn.CONFIRMED;
    }
}