package meetingRoom.project.Entites;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;;



@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Room {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "name", nullable = false)
        private String name;

        @Column(name = "capacity", nullable = false)
        private int capacity;

        @Column(name = "floor", nullable = false)
        private int floor;

        @Column(name = "hasProjector", nullable = true)
        private boolean hasProjector;

        @Column(name = "hasVideoConference", nullable = true)
        private boolean hasVideoConference;


        public Room(String name, int capacity, int floor,
                    boolean hasProjector, boolean hasVideoConference) {
                this.name = name;
                this.capacity = capacity;
                this.floor = floor;
                this.hasProjector = hasProjector;
                this.hasVideoConference = hasVideoConference;
        }

    }

