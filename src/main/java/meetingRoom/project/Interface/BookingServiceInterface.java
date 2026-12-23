package meetingRoom.project.Interface;

import meetingRoom.project.DTO.request.CreateBookingRequest;
import meetingRoom.project.DTO.response.BookingResponse;
import meetingRoom.project.Entites.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingServiceInterface {


    BookingResponse book(CreateBookingRequest bookingRequest);

    void check(CreateBookingRequest bookingRequest);

    boolean isAvailable(Room room, CreateBookingRequest bookingRequest);

    Optional<Room> recommendRoom(CreateBookingRequest bookingRequest);

    double  CalTimeUsingRoom(Room room, LocalDate date);
    void cancelBooking(Long bookingId);

    List<BookingResponse> getBookingsByDate(LocalDate date);


}
