package diary.controller;

import diary.service.AnalyticsService;
import diary.service.GradeCsvService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FileAndAnalyticsController {
    private final GradeCsvService csvService;
    private final AnalyticsService analyticsService;

    public FileAndAnalyticsController(GradeCsvService csvService, AnalyticsService analyticsService) {
        this.csvService = csvService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/grades/export")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"grades.csv\"");
        csvService.exportToCsv(response.getWriter());
    }

    @PostMapping("/grades/import")
    public ResponseEntity<String> importCsv(@RequestParam("file") MultipartFile file, 
                                            @RequestParam(defaultValue = "false") boolean updateExisting) {
        try {
            String result = csvService.importFromCsv(file, updateExisting);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка импорта: " + e.getMessage());
        }
    }

    @GetMapping("/analytics/summary")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }
}