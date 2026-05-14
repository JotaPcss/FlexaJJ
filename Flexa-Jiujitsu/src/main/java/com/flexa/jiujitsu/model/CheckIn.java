package com.flexa.jiujitsu.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "check_ins", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "class_session_id"})
})
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_session_id", nullable = false)
    private ClassSession classSession;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCheckIn status = StatusCheckIn.CONFIRMED;

    @CreationTimestamp
    @Column(name = "checked_in_at", updatable = false)
    private LocalDateTime checkedInAt;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;

    public enum StatusCheckIn {
        CONFIRMED,  // aluno fez check-in
        CANCELED,   // aluno cancelou antes da aula
        ATTENDED    // compareceu (atualizado após a aula)
    }

    public CheckIn() {}

    public CheckIn(User user, ClassSession classSession) {
        this.user = user;
        this.classSession = classSession;
        this.status = StatusCheckIn.CONFIRMED;
    }

    // Getters e Setters (gerar todos)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public ClassSession getClassSession() { return classSession; }
    public void setClassSession(ClassSession classSession) { this.classSession = classSession; }
    public StatusCheckIn getStatus() { return status; }
    public void setStatus(StatusCheckIn status) { this.status = status; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public LocalDateTime getCanceledAt() { return canceledAt; }
    public void setCanceledAt(LocalDateTime canceledAt) { this.canceledAt = canceledAt; }

	public void setCheckedInAt(LocalDateTime checkedInAt) {
		this.checkedInAt = checkedInAt;
	}
}