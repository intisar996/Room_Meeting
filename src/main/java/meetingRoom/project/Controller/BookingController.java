package meetingRoom.project.Controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import meetingRoom.project.DTO.request.CreateBookingRequest;
import meetingRoom.project.DTO.response.BookingResponse;
import meetingRoom.project.Interface.BookingServiceInterface;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
@CrossOrigin("*")
public class BookingController {

    private final BookingServiceInterface bookingService;


    @PostMapping
    public ResponseEntity<BookingResponse> book(
            @Valid @RequestBody CreateBookingRequest bookingRequest) {

        return ResponseEntity.ok(bookingService.book(bookingRequest));
    }


    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId) {

        bookingService.cancelBooking(bookingId);

        return ResponseEntity.noContent().build();
    }



    @GetMapping("/date")
    public ResponseEntity<List<BookingResponse>> getBookingsByDate(
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(bookingService.getBookingsByDate(date));
    }




}
