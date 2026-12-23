package meetingRoom.project.DTO.response;

import meetingRoom.project.Entites.Room;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {

    @Positive(message = "Room ID must be positive")
    private Long id;

    @NotBlank(message = "Room name cannot be blank")
    @Size(min = 2, max = 50,
            message = "Room name must be between 2 and 50 characters")
    private String name;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @NotNull(message = "Floor is required")
    @Min(value = 0, message = "Floor cannot be negative")
    private Integer floor;

    private boolean hasProjector;

    private boolean hasVideoConference;

    public static RoomResponse convertToDTO(Room entity) {

        return RoomResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .capacity(entity.getCapacity())
                .floor(entity.getFloor())
                .hasProjector(entity.isHasProjector())
                .hasVideoConference(entity.isHasVideoConference())
                .build();
    }

    public static List<RoomResponse> convertToDTO(List<Room> entityList) {

        List<RoomResponse>dtos = new ArrayList<>();

        for (Room entity : entityList) {
            dtos.add(convertToDTO(entity));
        }

        return dtos;
    }
}