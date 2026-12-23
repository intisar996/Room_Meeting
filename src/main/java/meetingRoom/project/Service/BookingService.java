package meetingRoom.project.Service;

import meetingRoom.project.DTO.request.CreateBookingRequest;
import meetingRoom.project.DTO.response.BookingResponse;
import meetingRoom.project.Entites.Booking;
import meetingRoom.project.Entites.Room;
import meetingRoom.project.Interface.BookingServiceInterface;
import meetingRoom.project.Repository.BookingRepository;
import meetingRoom.project.Repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;


@Service

public class BookingService implements BookingServiceInterface {

    @Autowired
    private  BookingRepository bookingRepository;
    @Autowired
    private  RoomRepository roomRepository;


    @Override
    public BookingResponse book(CreateBookingRequest bookingRequest) {


        check(bookingRequest);

        Room room = recommendRoom(bookingRequest)
                .orElseThrow(() -> new IllegalArgumentException("No suitable room available"));


        Booking booking = new Booking();

        booking.setTitle(bookingRequest.getTitle());
        booking.setOrganizerName(bookingRequest.getOrganizerName());
        booking.setNumOfPerson(bookingRequest.getNumOfPerson());
        booking.setDate(bookingRequest.getDate());
        booking.setStartTime(bookingRequest.getStartTime());
        booking.setEndTime(bookingRequest.getEndTime());
        booking.setHasProjector(bookingRequest.isHasProjector());
        booking.setHasVideo(bookingRequest.isHasVideo());
        booking.setRoom(room);

        Booking savedBooking = bookingRepository.save(booking);

        return BookingResponse.convertToDTO(savedBooking);
    }

    @Override
    public void check(CreateBookingRequest bookingRequest) {

        if (bookingRequest.getStartTime().isBefore(LocalTime.of(8, 0)) ||
                bookingRequest.getEndTime().isAfter(LocalTime.of(18, 0))
        ) {

            throw  new IllegalArgumentException("Working hours - 08:00 to 18:00");
        }

        if (!bookingRequest.getEndTime().isAfter(bookingRequest.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }


        long getMinutes = Duration.between(
                bookingRequest.getStartTime(),
                bookingRequest.getEndTime()
        ).toMinutes();

        if(getMinutes < 15 || getMinutes > 240) {
            throw new IllegalArgumentException("Booking must be 15 minutes to 4 hours.");
        }

    }

    @Override
    public boolean isAvailable(Room room, CreateBookingRequest bookingRequest) {
        List<Booking> bookings = bookingRepository.findByDate(bookingRequest.getDate());

         for (Booking booking : bookings){
             if(booking.getRoom().getId().equals(room.getId())) {
                 if (bookingRequest.getStartTime().isBefore(booking.getEndTime())
                         && bookingRequest.getEndTime().isAfter(booking.getStartTime())) {
                     return false;
                 }
             }

         }
        return  true;
    }

    @Override
    public Optional<Room> recommendRoom(CreateBookingRequest bookingRequest) {

        Room roomb = null;
        List<Room> rooms = roomRepository.findAll();
        for (Room room : rooms) {
            if (room.getCapacity() >= bookingRequest.getNumOfPerson()
                    && (!bookingRequest.isHasProjector() || room.isHasProjector())
                    && (!bookingRequest.isHasVideo() || room.isHasVideoConference())
                    && isAvailable(room, bookingRequest)) {
                if ( roomb == null || room.getCapacity() < roomb.getCapacity()) {
                    roomb = room;
                }
            }
        }

        return   Optional.ofNullable(roomb);
    }

    @Override
    public double CalTimeUsingRoom(Room room, LocalDate date) {

        List<Booking> bookings = bookingRepository.findByDate(date);

        long totalMinutes = 0;

        for (Booking booking : bookings) {
            if (booking.getRoom().getId().equals(room.getId())) {

                totalMinutes += Duration.between(
                        booking.getStartTime(),
                        booking.getEndTime()
                ).toMinutes();
            }
        }

        return totalMinutes / 600.0 * 100;
    }


    @Override
    public void cancelBooking(Long bookingId) {

        if (bookingRepository.existsById(bookingId)) {
            bookingRepository.deleteById(bookingId);
        } else {
            throw new IllegalArgumentException("Booking not found");
        }
    }

    @Override
    public List<BookingResponse> getBookingsByDate(LocalDate date) {

        List<Booking> bookings = bookingRepository.findByDate(date);

        return BookingResponse.convertToDTO(bookings);
    }
}
