package com.gym.config;

import com.gym.entity.FitnessClass;
import com.gym.entity.Instructor;
import com.gym.entity.User;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import org.mindrot.jbcrypt.BCrypt;

@Singleton
@Startup
public class DataSeeder {

    @PersistenceContext(unitName = "fitnessPU")
    private EntityManager em;

    @PostConstruct
    public void seed() {
        Long userCount = em.createQuery("SELECT COUNT(u) FROM User u", Long.class)
                .getSingleResult();

        if (userCount > 0) {
            return;
        }

        String adminHash = BCrypt.hashpw("Admin123!", BCrypt.gensalt(12));
        String coachHash = BCrypt.hashpw("Coach123!", BCrypt.gensalt(12));
        String memberHash = BCrypt.hashpw("Member123!", BCrypt.gensalt(12));

        User admin = new User("Admin User", "admin@gym.local", adminHash, User.Role.ADMIN);
        User coachUser = new User("Elena Rostova", "coach@gym.local", coachHash, User.Role.INSTRUCTOR);
        User member1 = new User("Rayen Member", "member@gym.local", memberHash, User.Role.MEMBER);
        User member2 = new User("Sara Member", "sara@gym.local", memberHash, User.Role.MEMBER);

        em.persist(admin);
        em.persist(coachUser);
        em.persist(member1);
        em.persist(member2);

        Instructor instructor = new Instructor(coachUser, "Yoga & Mobility");
        em.persist(instructor);

        FitnessClass yoga = new FitnessClass(
                "Morning Flow Yoga",
                "Studio A",
                LocalDateTime.now().plusDays(1).withHour(9).withMinute(0),
                1,
                instructor
        );

        FitnessClass hiit = new FitnessClass(
                "HIIT Burn",
                "Studio B",
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(30),
                15,
                instructor
        );

        em.persist(yoga);
        em.persist(hiit);
    }
}