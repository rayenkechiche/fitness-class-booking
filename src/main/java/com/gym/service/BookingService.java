package com.gym.service;

import com.gym.entity.Booking;
import com.gym.entity.FitnessClass;
import com.gym.entity.User;
import com.gym.entity.WaitlistEntry;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@Stateless
public class BookingService {

    @PersistenceContext(unitName = "fitnessPU")
    private EntityManager em;

    @Transactional
    public Booking bookClass(Long classId, Long memberId) {
        FitnessClass fitnessClass = em.find(FitnessClass.class, classId, LockModeType.PESSIMISTIC_WRITE);
        if (fitnessClass == null) {
            throw new IllegalArgumentException("Class not found");
        }

        User member = em.find(User.class, memberId);
        if (member == null) {
            throw new IllegalArgumentException("User not found");
        }

        Long existingActive = em.createQuery(
                "SELECT COUNT(b) FROM Booking b WHERE b.fitnessClass.id = :cid AND b.member.id = :mid AND b.status = :status",
                Long.class)
                .setParameter("cid", classId)
                .setParameter("mid", memberId)
                .setParameter("status", Booking.Status.CONFIRMED)
                .getSingleResult();
        if (existingActive > 0) {
            throw new IllegalStateException("Member already has a confirmed booking for this class.");
        }

        long confirmedCount = em.createQuery(
                "SELECT COUNT(b) FROM Booking b WHERE b.fitnessClass.id = :cid AND b.status = :status",
                Long.class)
                .setParameter("cid", classId)
                .setParameter("status", Booking.Status.CONFIRMED)
                .getSingleResult();

        if (confirmedCount >= fitnessClass.getCapacity()) {
            throw new IllegalStateException("Class is full. Please join the waitlist.");
        }

        Booking booking = new Booking(fitnessClass, member);
        em.persist(booking);
        return booking;
    }

    @Transactional
    public WaitlistEntry joinWaitlist(Long classId, Long memberId) {
        FitnessClass fitnessClass = em.find(FitnessClass.class, classId, LockModeType.PESSIMISTIC_WRITE);
        if (fitnessClass == null) {
            throw new IllegalArgumentException("Class not found");
        }

        User member = em.find(User.class, memberId);
        if (member == null) {
            throw new IllegalArgumentException("User not found");
        }

        Long alreadyWaiting = em.createQuery(
                "SELECT COUNT(w) FROM WaitlistEntry w WHERE w.fitnessClass.id = :cid AND w.member.id = :mid",
                Long.class)
                .setParameter("cid", classId)
                .setParameter("mid", memberId)
                .getSingleResult();
        if (alreadyWaiting > 0) {
            throw new IllegalStateException("Member is already on the waitlist.");
        }

        Integer maxPos = em.createQuery(
                "SELECT MAX(w.position) FROM WaitlistEntry w WHERE w.fitnessClass.id = :cid",
                Integer.class)
                .setParameter("cid", classId)
                .getSingleResult();

        int nextPos = (maxPos == null) ? 1 : maxPos + 1;
        WaitlistEntry entry = new WaitlistEntry(fitnessClass, member, nextPos);
        em.persist(entry);
        return entry;
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = em.find(Booking.class, bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }

        FitnessClass fitnessClass = em.find(
                FitnessClass.class,
                booking.getFitnessClass().getId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        Booking lockedBooking = em.find(Booking.class, bookingId, LockModeType.PESSIMISTIC_WRITE);
        if (lockedBooking == null || lockedBooking.getStatus() == Booking.Status.CANCELLED) {
            return;
        }

        lockedBooking.setStatus(Booking.Status.CANCELLED);

        List<WaitlistEntry> waitlist = em.createQuery(
                "SELECT w FROM WaitlistEntry w JOIN FETCH w.member WHERE w.fitnessClass.id = :cid ORDER BY w.position ASC, w.id ASC",
                WaitlistEntry.class)
                .setParameter("cid", fitnessClass.getId())
                .setMaxResults(1)
                .getResultList();

        if (!waitlist.isEmpty()) {
            WaitlistEntry first = waitlist.get(0);
            Booking promoted = new Booking(fitnessClass, first.getMember());
            em.persist(promoted);
            em.remove(first);
        }
    }

    public List<FitnessClass> findAllClasses() {
        return em.createQuery(
                "SELECT DISTINCT fc FROM FitnessClass fc LEFT JOIN FETCH fc.instructor ORDER BY fc.id",
                FitnessClass.class)
                .getResultList();
    }

    public List<Booking> findBookingsByClassId(Long classId) {
        return em.createQuery(
                "SELECT b FROM Booking b JOIN FETCH b.member JOIN FETCH b.fitnessClass WHERE b.fitnessClass.id = :classId ORDER BY b.id",
                Booking.class)
                .setParameter("classId", classId)
                .getResultList();
    }
}