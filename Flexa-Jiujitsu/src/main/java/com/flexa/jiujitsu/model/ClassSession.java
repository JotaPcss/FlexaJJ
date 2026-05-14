package com.flexa.jiujitsu.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_sessions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"session_date", "start_time"})
})
public class ClassSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule; // pode ser nulo se for aula extra

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "class_name", nullable = false, length = 80)
    private String className;

    @Column(name = "max_capacity", nullable = false)
    private Integer maxCapacity;

    @Column(name = "is_exception", nullable = false)
    private Boolean isException = false; 

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Schedule getSchedule() {
		return schedule;
	}

	public void setSchedule(Schedule schedule) {
		this.schedule = schedule;
	}

	public LocalDate getSessionDate() {
		return sessionDate;
	}

	public void setSessionDate(LocalDate sessionDate) {
		this.sessionDate = sessionDate;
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

	public Boolean getIsException() {
		return isException;
	}

	public void setIsException(Boolean isException) {
		this.isException = isException;
	}

	public StatusSession getStatus() {
		return status;
	}

	public void setStatus(StatusSession status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSession status = StatusSession.SCHEDULED;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Enum interno
    public enum StatusSession {
        SCHEDULED,  
        CANCELED    
    }

    // Construtores
    public ClassSession() {}

    public ClassSession(Schedule schedule, LocalDate sessionDate, LocalTime startTime,
                        String className, Integer maxCapacity) {
        this.schedule = schedule;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.className = className;
        this.maxCapacity = maxCapacity;
    }

 
}