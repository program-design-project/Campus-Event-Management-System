import java.util.ArrayList;
import java.util.List;

public class Event {
    private final String id;
    private final String title;
    private final String location;
    private final String time;
    private final int capacity;
    private final String organizerId;
    private final List<String> participants;

    public Event(String id, String title, String location, String time,
                 int capacity, String organizerId, List<String> participants) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.time = time;
        this.capacity = capacity;
        this.organizerId = organizerId;
        this.participants = new ArrayList<>(participants);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public String getTime() {
        return time;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public List<String> getParticipants() {
        return new ArrayList<>(participants);
    }

    public int getParticipantCount() {
        return participants.size();
    }

    public boolean isFull() {
        return participants.size() >= capacity;
    }

    public boolean hasParticipant(String studentId) {
        return participants.contains(studentId);
    }

    public String getCapacityDisplay() {
        return participants.size() + " / " + capacity;
    }

    public String getParticipantsDisplay() {
        return participants.isEmpty() ? "無" : String.join(", ", participants);
    }
}