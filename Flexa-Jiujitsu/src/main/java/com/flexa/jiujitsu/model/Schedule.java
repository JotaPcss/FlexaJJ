	package com.flexa.jiujitsu.model;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(name = "schedules", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"day_of_week", "start_time"})
})
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek; // MONDAY, TUESDAY, ..., SATURDAY

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public DayOfWeek getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(DayOfWeek dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public String getClassName() {
		return className;
	}

	public void setClassName(String className) {
		this.className = className;
	}

	public Integer getMaxCapacity() {
		return maxCapacity;
	}

	public void setMaxCapacity(Integer maxCapacity) {
		this.maxCapacity = maxCapacity;
	}

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "class_name", nullable = false, length = 80)
    private String className;

    @Column(name = "max_capacity", nullable = false)
    private Integer maxCapacity = 50;

    @Column(nullable = false)
    private Boolean active = true;

    // Construtores
    public Schedule() {}

    public Schedule(DayOfWeek dayOfWeek, LocalTime startTime, String className, Integer maxCapacity) {
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.className = className;
        this.maxCapacity = maxCapacity;
    }

}