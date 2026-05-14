package com.flexa.jiujitsu.repository;

import com.flexa.jiujitsu.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.DayOfWeek;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByActiveTrueOrderByStartTime();
    List<Schedule> findByDayOfWeekAndActiveTrue(DayOfWeek dayOfWeek);
}