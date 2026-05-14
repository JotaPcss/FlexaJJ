package com.flexa.jiujitsu.service;

import com.flexa.jiujitsu.model.ClassSession;
import com.flexa.jiujitsu.model.Schedule;
import com.flexa.jiujitsu.repository.ClassSessionRepository;
import com.flexa.jiujitsu.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class ClassSessionService {

    private final ScheduleRepository scheduleRepository;
    private final ClassSessionRepository classSessionRepository;

    @Value("${checkin.advance.days}")
    private int advanceDays;

    public ClassSessionService(ScheduleRepository scheduleRepository,
                               ClassSessionRepository classSessionRepository) {
        this.scheduleRepository = scheduleRepository;
        this.classSessionRepository = classSessionRepository;
    }

    /**
     * Executado automaticamente todos os dias às 3h da manhã.
     * Gera ClassSession para os próximos 'advanceDays' dias.
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void gerarSessoesAutomaticamente() {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(advanceDays);

        List<Schedule> schedules = scheduleRepository.findByActiveTrueOrderByStartTime();

        for (LocalDate data = hoje; data.isBefore(limite); data = data.plusDays(1)) {
            DayOfWeek diaSemana = data.getDayOfWeek();

            for (Schedule schedule : schedules) {
                if (schedule.getDayOfWeek() == diaSemana) {
                    // Verifica se já existe sessão para essa data e horário
                    if (classSessionRepository
                            .findBySessionDateAndStartTime(data, schedule.getStartTime())
                            .isEmpty()) {
                        ClassSession session = new ClassSession(
                                schedule,
                                data,
                                schedule.getStartTime(),
                                schedule.getClassName(),
                                schedule.getMaxCapacity()
                        );
                        classSessionRepository.save(session);
                    }
                }
            }
        }
    }
}