package meetingRoom.project.DTO.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class CreateBookingRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Organizer name is required")
    private String organizerName;

    @NotNull(message = "Number of persons is required")
    @Min(value = 1)
    private Integer numOfPerson;

    @NotNull(message = "Booking date is required")
    @FutureOrPresent
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    private boolean hasProjector;

    private boolean hasVideo;

    @NotNull(message = "Room ID is required")
    @Positive
    private Long roomId;
}