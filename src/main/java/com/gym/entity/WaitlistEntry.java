package com.gym.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "waitlist_entries")
public class WaitlistEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "class_id")
    private FitnessClass fitnessClass;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id")
    private User member;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    public WaitlistEntry() {}

    public WaitlistEntry(FitnessClass fitnessClass, User member, int position) {
        this.fitnessClass = fitnessClass;
        this.member = member;
        this.position = position;
        this.joinedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public FitnessClass getFitnessClass() { return fitnessClass; }
    public void setFitnessClass(FitnessClass fitnessClass) { this.fitnessClass = fitnessClass; }
    public User getMember() { return member; }
    public void setMember(User member) { this.member = member; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}