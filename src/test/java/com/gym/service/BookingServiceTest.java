package com.gym.service;

import com.gym.entity.Booking;
import com.gym.entity.FitnessClass;
import com.gym.entity.User;
import com.gym.entity.WaitlistEntry;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private EntityManager em;

    @InjectMocks
    private BookingService bookingService;

    private void setId(Object entity, Long id) throws Exception {
        Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }

    @Test
    void bookClass_throwsWhenFull() throws Exception {
        FitnessClass fc = new FitnessClass("Yoga", "Studio A", LocalDateTime.now().plusDays(1), 1, null);
        setId(fc, 10L);
        User member = new User("Member", "m@gym.local", "$2a$12$hash", User.Role.MEMBER);
        setId(member, 3L);

        when(em.find(FitnessClass.class, 10L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(fc);
        when(em.find(User.class, 3L)).thenReturn(member);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> countQuery = mock(TypedQuery.class);
        AtomicInteger callIndex = new AtomicInteger(0);
        when(em.createQuery(contains("COUNT(b)"), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.setParameter(anyString(), any())).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenAnswer(inv -> callIndex.getAndIncrement() == 0 ? 0L : 1L);

        assertThrows(IllegalStateException.class, () -> bookingService.bookClass(10L, 3L));
    }

    @Test
    void cancelBooking_promotesFirstWaitlistEntryAtomically() throws Exception {
        FitnessClass fc = new FitnessClass("Yoga", "Studio A", LocalDateTime.now().plusDays(1), 1, null);
        setId(fc, 10L);

        User member1 = new User("M1", "m1@gym.local", "$2a$12$hash", User.Role.MEMBER);
        setId(member1, 1L);
        User member2 = new User("M2", "m2@gym.local", "$2a$12$hash", User.Role.MEMBER);
        setId(member2, 2L);

        Booking existing = new Booking(fc, member1);
        setId(existing, 100L);

        WaitlistEntry entry = new WaitlistEntry(fc, member2, 1);
        setId(entry, 200L);

        when(em.find(Booking.class, 100L)).thenReturn(existing);
        when(em.find(FitnessClass.class, 10L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(fc);
        when(em.find(Booking.class, 100L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(existing);

        @SuppressWarnings("unchecked")
        TypedQuery<WaitlistEntry> waitQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("FROM WaitlistEntry"), eq(WaitlistEntry.class))).thenReturn(waitQuery);
        when(waitQuery.setParameter(anyString(), any())).thenReturn(waitQuery);
        when(waitQuery.setMaxResults(1)).thenReturn(waitQuery);
        when(waitQuery.getResultList()).thenReturn(List.of(entry));

        bookingService.cancelBooking(100L);

        assertEquals(Booking.Status.CANCELLED, existing.getStatus());
        verify(em).persist(argThat((Object o) ->
                o instanceof Booking b && b.getMember().equals(member2) && b.getStatus() == Booking.Status.CONFIRMED
        ));
        verify(em).remove(entry);
    }
}