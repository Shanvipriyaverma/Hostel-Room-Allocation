import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HostelManager manager = new HostelManager();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    handleRequestRoom(scanner, manager);
                    break;
                case 2:
                    manager.allocateRooms();
                    break;
                case 3:
                    manager.searchStudent(readText(scanner, "Enter Student ID to search: "));
                    break;
                case 4:
                    manager.vacateRoom(readText(scanner, "Enter Room ID to vacate (H101 / H102): "));
                    break;
                case 5:
                    manager.displayRooms();
                    break;
                case 6:
                    manager.displayAllocatedStudents();
                    break;
                case 7:
                    manager.displayWaitingQueue();
                    break;
                case 8:
                    manager.saveData();
                    break;
                case 9:
                    manager.saveData();
                    System.out.println("Thank you for using the Hostel Room Allocation System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 9.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void handleRequestRoom(Scanner scanner, HostelManager manager) {
        String studentId = readText(scanner, "Enter Student ID: ");
        String studentName = readText(scanner, "Enter Student Name: ");
        System.out.println("Urgency levels: 1 = Normal, 2 = High, 3 = Urgent");
        int urgency = readIntInRange(scanner, "Enter urgency level (1-3): ", 1, 3);
        manager.requestRoom(studentId, studentName, urgency);
    }

    private static void printMenu() {
        System.out.println("========================================");
        System.out.println("     HOSTEL ROOM ALLOCATION SYSTEM      ");
        System.out.println("========================================");
        System.out.println("1. Request Room");
        System.out.println("2. Allocate Room");
        System.out.println("3. Search Student");
        System.out.println("4. Vacate Room");
        System.out.println("5. Display Rooms");
        System.out.println("6. Display Allocated Students");
        System.out.println("7. Display Waiting Queue");
        System.out.println("8. Save Data");
        System.out.println("9. Exit");
        System.out.println("========================================");
    }

    private static String readText(Scanner scanner, String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            } else if (input.contains("|")) {
                System.out.println("Input cannot contain the '|' character. Please try again.");
                input = "";
            }
        } while (input.isEmpty());
        return input;
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }
}

class Student {

    public static final int NORMAL = 1;
    public static final int HIGH = 2;
    public static final int URGENT = 3;

    private final String studentId;
    private final String studentName;
    private final int urgencyLevel;

    public Student(String studentId, String studentName, int urgencyLevel) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.urgencyLevel = urgencyLevel;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getUrgencyLevel() {
        return urgencyLevel;
    }

    public static String urgencyToText(int level) {
        switch (level) {
            case URGENT:
                return "Urgent";
            case HIGH:
                return "High";
            default:
                return "Normal";
        }
    }

    @Override
    public String toString() {
        return studentId + " - " + studentName + " (" + urgencyToText(urgencyLevel) + ")";
    }
}

class Room {

    private final String roomId;
    private boolean occupied;

    public Room(String roomId) {
        this.roomId = roomId;
        this.occupied = false;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void occupy() {
        occupied = true;
    }

    public void vacate() {
        occupied = false;
    }

    @Override
    public String toString() {
        return roomId + " [" + (occupied ? "Occupied" : "Available") + "]";
    }
}

class AllocationRequest implements Comparable<AllocationRequest> {

    private static long sequenceCounter = 0;

    private final Student student;
    private final long requestTime;
    private final int urgency;
    private final long sequenceNumber;

    public AllocationRequest(Student student, long requestTime) {
        this.student = student;
        this.urgency = student.getUrgencyLevel();
        this.requestTime = requestTime;
        this.sequenceNumber = ++sequenceCounter;
    }

    public Student getStudent() {
        return student;
    }

    public long getRequestTime() {
        return requestTime;
    }

    public int getUrgency() {
        return urgency;
    }

    public String getFormattedRequestTime() {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date(requestTime));
    }

    @Override
    public int compareTo(AllocationRequest other) {
        if (this.urgency != other.urgency) {
            return Integer.compare(other.urgency, this.urgency);
        }

        if (this.requestTime != other.requestTime) {
            return Long.compare(this.requestTime, other.requestTime);
        }

        return Long.compare(this.sequenceNumber, other.sequenceNumber);
    }

    @Override
    public String toString() {
        return student.getStudentName() + " [" + Student.urgencyToText(urgency) + "]";
    }
}

class RoomAssignment {

    private final String roomId;
    private final Student student;

    public RoomAssignment(String roomId, Student student) {
        this.roomId = roomId;
        this.student = student;
    }

    public String getRoomId() {
        return roomId;
    }

    public Student getStudent() {
        return student;
    }

    @Override
    public String toString() {
        return "Room " + roomId + " -> " + student.getStudentName() + " (" + student.getStudentId() + ")";
    }
}

class HostelManager {

    private static final String DATA_FILE = "hostel_rooms.txt";
    private static final String[] ROOM_IDS = {"H101", "H102"};

    private final Map<String, Student> studentMap = new HashMap<>();
    private final Map<String, Room> roomMap = new LinkedHashMap<>();
    private final LinkedList<RoomAssignment> assignmentList = new LinkedList<>();
    private final PriorityQueue<AllocationRequest> waitingQueue = new PriorityQueue<>();

    public HostelManager() {
        for (String roomId : ROOM_IDS) {
            roomMap.put(roomId, new Room(roomId));
        }
        loadData();
    }

    public void requestRoom(String rawId, String studentName, int urgency) {
        String studentId = rawId.trim().toUpperCase();

        if (studentMap.containsKey(studentId)) {
            System.out.println("Error: Student ID " + studentId + " already exists. Each ID must be unique.");
            return;
        }

        Student student = new Student(studentId, studentName, urgency);
        studentMap.put(studentId, student);

        waitingQueue.add(new AllocationRequest(student, System.currentTimeMillis()));
        System.out.println("Request recorded for " + studentName + ".");

        if (findFreeRoom() == null) {
            System.out.println("No room available. Request added to priority queue.");
        } else {
            System.out.println("Rooms are free. Choose 'Allocate Room' to assign one.");
        }
    }

    public void allocateRooms() {
        if (waitingQueue.isEmpty()) {
            System.out.println("No pending requests in the queue.");
            return;
        }

        Room freeRoom = findFreeRoom();
        if (freeRoom == null) {
            System.out.println("No room available. Requests remain in the queue.");
            return;
        }

        while (!waitingQueue.isEmpty() && freeRoom != null) {
            AllocationRequest next = waitingQueue.poll();
            assignRoom(freeRoom, next.getStudent());
            freeRoom = findFreeRoom();
        }
    }

    private void assignRoom(Room room, Student student) {
        room.occupy();
        assignmentList.add(new RoomAssignment(room.getRoomId(), student));
        System.out.println("Room " + room.getRoomId() + " assigned to " + student.getStudentName()
                + " [" + Student.urgencyToText(student.getUrgencyLevel()) + "]");
    }

    public void searchStudent(String rawId) {
        String studentId = rawId.trim().toUpperCase();
        Student student = studentMap.get(studentId);

        if (student == null) {
            System.out.println("Student " + studentId + " not found.");
            return;
        }

        System.out.println("---------- Student Details ----------");
        System.out.println("Student ID : " + student.getStudentId());
        System.out.println("Name       : " + student.getStudentName());
        System.out.println("Urgency    : " + Student.urgencyToText(student.getUrgencyLevel()));

        RoomAssignment assignment = findAssignmentByStudentId(studentId);
        if (assignment != null) {
            System.out.println("Status     : Allocated to room " + assignment.getRoomId());
        } else if (isInWaitingQueue(studentId)) {
            System.out.println("Status     : Waiting in priority queue");
        } else {
            System.out.println("Status     : Not allocated (no active room)");
        }
    }

    public void vacateRoom(String rawRoomId) {
        String roomId = rawRoomId.trim().toUpperCase();
        Room room = roomMap.get(roomId);

        if (room == null) {
            System.out.println("Invalid room ID: " + roomId + ". Valid rooms are H101 and H102.");
            return;
        }

        if (!room.isOccupied()) {
            System.out.println("Room " + roomId + " is already vacant.");
            return;
        }

        Iterator<RoomAssignment> iterator = assignmentList.iterator();
        while (iterator.hasNext()) {
            RoomAssignment assignment = iterator.next();
            if (assignment.getRoomId().equals(roomId)) {
                System.out.println("Student " + assignment.getStudent().getStudentName()
                        + " has vacated room " + roomId + ".");
                iterator.remove();
                break;
            }
        }
        room.vacate();

        if (waitingQueue.isEmpty()) {
            System.out.println("No pending requests. Room " + roomId + " is now available.");
        } else {
            AllocationRequest next = waitingQueue.poll();
            System.out.println("Highest-priority waiting request is served automatically:");
            assignRoom(room, next.getStudent());
        }
    }

    public void displayRooms() {
        System.out.println(String.format("%-10s %-12s %s", "Room ID", "Status", "Occupied By"));
        System.out.println("-------------------------------------------------");

        for (Room room : roomMap.values()) {
            String status = room.isOccupied() ? "Occupied" : "Available";
            String occupant = "-";

            if (room.isOccupied()) {
                RoomAssignment assignment = findAssignmentByRoomId(room.getRoomId());
                if (assignment != null) {
                    occupant = assignment.getStudent().getStudentName()
                            + " (" + assignment.getStudent().getStudentId() + ")";
                }
            }
            System.out.println(String.format("%-10s %-12s %s", room.getRoomId(), status, occupant));
        }
    }

    public void displayAllocatedStudents() {
        if (assignmentList.isEmpty()) {
            System.out.println("No students are currently allocated a room.");
            return;
        }

        System.out.println(String.format("%-10s %-12s %-15s %s", "Room ID", "Student ID", "Name", "Urgency"));
        System.out.println("-----------------------------------------------------");

        for (RoomAssignment assignment : assignmentList) {
            Student s = assignment.getStudent();
            System.out.println(String.format("%-10s %-12s %-15s %s",
                    assignment.getRoomId(),
                    s.getStudentId(),
                    s.getStudentName(),
                    Student.urgencyToText(s.getUrgencyLevel())));
        }
    }

    public void displayWaitingQueue() {
        if (waitingQueue.isEmpty()) {
            System.out.println("The waiting queue is empty.");
            return;
        }

        List<AllocationRequest> sortedRequests = new ArrayList<>(waitingQueue);
        Collections.sort(sortedRequests);

        System.out.println(String.format("%-5s %-12s %-15s %-9s %s",
                "Pos", "Student ID", "Name", "Urgency", "Requested At"));
        System.out.println("---------------------------------------------------------------------");

        int position = 1;
        for (AllocationRequest request : sortedRequests) {
            Student s = request.getStudent();
            System.out.println(String.format("%-5d %-12s %-15s %-9s %s",
                    position,
                    s.getStudentId(),
                    s.getStudentName(),
                    Student.urgencyToText(s.getUrgencyLevel()),
                    request.getFormattedRequestTime()));
            position++;
        }
    }

    public void saveData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println("# Hostel Room Allocation Data - do not edit manually");

            for (Student s : studentMap.values()) {
                writer.println("STUDENT|" + s.getStudentId() + "|" + s.getStudentName()
                        + "|" + s.getUrgencyLevel());
            }

            for (RoomAssignment assignment : assignmentList) {
                writer.println("ASSIGN|" + assignment.getRoomId() + "|"
                        + assignment.getStudent().getStudentId());
            }

            List<AllocationRequest> sortedRequests = new ArrayList<>(waitingQueue);
            Collections.sort(sortedRequests);
            for (AllocationRequest request : sortedRequests) {
                writer.println("PENDING|" + request.getStudent().getStudentId() + "|"
                        + request.getRequestTime());
            }

            System.out.println("Data saved successfully to " + DATA_FILE + ".");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            System.out.println("No saved data found. Starting with an empty hostel.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    String[] parts = line.split("\\|");

                    if (parts[0].equals("STUDENT")) {
                        Student student = new Student(parts[1], parts[2], Integer.parseInt(parts[3]));
                        studentMap.put(student.getStudentId(), student);

                    } else if (parts[0].equals("ASSIGN")) {
                        Room room = roomMap.get(parts[1]);
                        Student student = studentMap.get(parts[2]);
                        if (room != null && student != null && !room.isOccupied()) {
                            room.occupy();
                            assignmentList.add(new RoomAssignment(room.getRoomId(), student));
                        }

                    } else if (parts[0].equals("PENDING")) {
                        Student student = studentMap.get(parts[1]);
                        if (student != null) {
                            waitingQueue.add(new AllocationRequest(student, Long.parseLong(parts[2])));
                        }
                    }
                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid line in data file: " + line);
                }
            }
            System.out.println("Data loaded from " + DATA_FILE + ".");

        } catch (IOException e) {
            System.out.println("Error reading data file: " + e.getMessage());
        }
    }

    private Room findFreeRoom() {
        for (Room room : roomMap.values()) {
            if (!room.isOccupied()) {
                return room;
            }
        }
        return null;
    }

    private RoomAssignment findAssignmentByRoomId(String roomId) {
        for (RoomAssignment assignment : assignmentList) {
            if (assignment.getRoomId().equals(roomId)) {
                return assignment;
            }
        }
        return null;
    }

    private RoomAssignment findAssignmentByStudentId(String studentId) {
        for (RoomAssignment assignment : assignmentList) {
            if (assignment.getStudent().getStudentId().equals(studentId)) {
                return assignment;
            }
        }
        return null;
    }

    private boolean isInWaitingQueue(String studentId) {
        for (AllocationRequest request : waitingQueue) {
            if (request.getStudent().getStudentId().equals(studentId)) {
                return true;
            }
        }
        return false;
    }
}
