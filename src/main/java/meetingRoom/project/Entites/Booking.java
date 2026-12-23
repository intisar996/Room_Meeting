package meetingRoom.project.Entites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;



@Entity
@Setter
@Getter
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "title", nullable = false)
    private String title;
    @Column(name = "name", nullable = false)
    private String organizerName;

    private int numOfPerson;

    @Column(name = "booking_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd")

    private LocalDate date;
    @DateTimeFormat(pattern = "HH:mm")

    private LocalTime startTime;
    @DateTimeFormat(pattern = "HH:mm")

    private LocalTime endTime;

    private boolean hasProjector;

    private boolean hasVideo;

    @ManyToOne
    private Room room;
}
