package api;

import com.gym.api.dto.BookingDto;
import com.gym.api.dto.FitnessClassDto;
import com.gym.api.dto.InstructorSummaryDto;
import com.gym.entity.Booking;
import com.gym.entity.FitnessClass;
import com.gym.entity.WaitlistEntry;
import com.gym.service.BookingService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    @EJB
    private BookingService bookingService;

    @GET
    @Path("/classes")
    public List<FitnessClassDto> getClasses() {
        return bookingService.findAllClasses().stream()
                .map(this::toClassDto)
                .toList();
    }

    @GET
    @Path("/class/{classId}/bookings")
    public List<BookingDto> getClassBookings(@PathParam("classId") Long classId) {
        return bookingService.findBookingsByClassId(classId).stream()
                .map(this::toBookingDto)
                .toList();
    }

    @POST
    @Path("/class/{classId}/member/{memberId}")
    public Response bookClass(@PathParam("classId") Long classId,
                              @PathParam("memberId") Long memberId) {
        Booking booking = bookingService.bookClass(classId, memberId);
        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "bookingId", booking.getId(),
                        "status", booking.getStatus().name()
                ))
                .build();
    }

    @POST
    @Path("/class/{classId}/member/{memberId}/waitlist")
    public Response joinWaitlist(@PathParam("classId") Long classId,
                                 @PathParam("memberId") Long memberId) {
        WaitlistEntry entry = bookingService.joinWaitlist(classId, memberId);
        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "waitlistId", entry.getId(),
                        "position", entry.getPosition()
                ))
                .build();
    }

    @DELETE
    @Path("/{bookingId}")
    public Response cancelBooking(@PathParam("bookingId") Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return Response.ok(Map.of("message", "Booking cancelled and waitlist processed")).build();
    }

    private FitnessClassDto toClassDto(FitnessClass fc) {
        var inst = fc.getInstructor();
        var user = inst != null ? inst.getUser() : null;
        var instDto = inst == null ? null : new InstructorSummaryDto(
                inst.getId(),
                inst.getSpecialty(),
                user != null ? user.getId() : null,
                user != null ? user.getFullName() : null,
                user != null ? user.getEmail() : null,
                user != null ? user.getRole().name() : null
        );
        return new FitnessClassDto(
                fc.getId(),
                fc.getName(),
                fc.getRoom(),
                fc.getCapacity(),
                fc.getStartTime(),
                instDto
        );
    }

    private BookingDto toBookingDto(Booking b) {
        return new BookingDto(
                b.getId(),
                b.getFitnessClass().getId(),
                b.getFitnessClass().getName(),
                b.getMember().getId(),
                b.getMember().getFullName(),
                b.getStatus().name(),
                b.getCreatedAt()
        );
    }
}