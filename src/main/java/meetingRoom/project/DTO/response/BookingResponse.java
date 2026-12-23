package meetingRoom.project.DTO.response;
import meetingRoom.project.Entites.Booking;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse  {

    @Positive(message = "Booking ID must be positive")
    private Long id;

    @NotBlank(message = "Title cannot be blank")
    @Size(min = 3, max = 100,
            message = "Title must be between 3 and 100 characters")
    private String title;

    @NotBlank(message = "Organizer name cannot be blank")
    private String organizerName;

    @NotNull(message = "Number of persons is required")
    @Min(value = 1, message = "Number of persons must be at least 1")
    private Integer numOfPerson;

    @NotNull(message = "Booking date is required")
    @FutureOrPresent(message = "Booking date cannot be in the past")
    private LocalDate date;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    private boolean hasProjector;

    private boolean hasVideo;

    @NotNull(message = "Room ID is required")
    @Positive(message = "Room ID must be positive")
    private Long roomId;

    public static BookingResponse  convertToDTO(Booking entity) {

        return BookingResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .organizerName(entity.getOrganizerName())
                .numOfPerson(entity.getNumOfPerson())
                .date(entity.getDate())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .hasProjector(entity.isHasProjector())
                .hasVideo(entity.isHasVideo())
                .roomId(entity.getRoom().getId())
                .build();
    }

    public static List<BookingResponse> convertToDTO(
            List<Booking> entityList) {

        List<BookingResponse> dtos = new ArrayList<>();

        for (Booking entity : entityList) {
            dtos.add(convertToDTO(entity));
        }

        return dtos;
    }
}