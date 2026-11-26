package diary.dto;

import java.time.LocalDate;
import java.util.UUID;

public class GradeDto {
    private UUID id;
    private UUID studentId;
    private String subject;
    private int value;
    private LocalDate date;
    private String status;
    private int version;
    private boolean archived;

    // Геттеры и сеттеры (обязательно сгенерируй или вставь)
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public void setStudentId(UUID studentId) { this.studentId = studentId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public int getValue() { return value; }
    public void setValue(int value) { this.value = value; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
}