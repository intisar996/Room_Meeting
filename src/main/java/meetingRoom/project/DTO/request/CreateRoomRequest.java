package meetingRoom.project.DTO.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRoomRequest {

    @NotBlank(message = "Room name is required")
    @Size(min = 2, max = 50)
    private String name;

    @NotNull(message = "Capacity is required")
    @Min(value = 1)
    private Integer capacity;

    @NotNull(message = "Floor is required")
    @Min(value = 0)
    private Integer floor;

    private boolean hasProjector;

    private boolean hasVideoConference;
}