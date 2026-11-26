package diary.dto;

import java.util.List;
import java.util.UUID;

public class BulkActionRequest {
    private List<UUID> ids;
    private String action; // "ARCHIVE", "RESTORE", "CHANGE_STATUS"
    private String newStatus; // Для CHANGE_STATUS (ACTIVE, CORRECTED, DELETED)

    public List<UUID> getIds() { return ids; }
    public void setIds(List<UUID> ids) { this.ids = ids; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }
}