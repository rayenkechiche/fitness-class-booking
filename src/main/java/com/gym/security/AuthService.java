package com.gym.security;

import com.gym.entity.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class AuthService {

    @PersistenceContext(unitName = "fitnessPU")
    private EntityManager em;

    public record SessionUser(Long id, String fullName, String email, User.Role role) {}

    public SessionUser authenticate(String email, String password) {
        if (email == null || password == null || email.isBlank() || password.isBlank()) {
            return null;
        }
        try {
            User user = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)",
                    User.class)
                    .setParameter("email", email.trim())
                    .getSingleResult();

            String hash = user.getPasswordHash();
            if (hash == null || !hash.startsWith("$2")) {
                return null;
            }
            if (!BCrypt.checkpw(password, hash)) {
                return null;
            }
            return new SessionUser(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
        } catch (NoResultException ex) {
            return null;
        }
    }
}