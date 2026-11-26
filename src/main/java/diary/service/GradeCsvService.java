package diary.service;

import diary.domain.Grade;
import diary.domain.GradeStatus;
import diary.domain.Student;
import diary.repository.GradeRepository;
import diary.repository.StudentRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalDate;
import java.util.List;

@Service
public class GradeCsvService {
    private final GradeRepository gradeRepo;
    private final StudentRepository studentRepo;

    public GradeCsvService(GradeRepository gradeRepo, StudentRepository studentRepo) {
        this.gradeRepo = gradeRepo;
        this.studentRepo = studentRepo;
    }

    public void exportToCsv(Writer writer) throws IOException {
        List<Grade> grades = gradeRepo.findAll();
        try (CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("ID", "StudentEmail", "Subject", "Value", "Date", "Status"))) {
            for (Grade g : grades) {
                printer.printRecord(
                        g.getId().toString(),
                        g.getStudent().getEmail(),
                        g.getSubject(),
                        g.getValue(),
                        g.getDate().toString(),
                        g.getStatus().name()
                );
            }
        }
    }

    @Transactional
    public String importFromCsv(MultipartFile file, boolean updateExisting) throws Exception {
        int success = 0;
        int failed = 0;
        
        try (Reader reader = new InputStreamReader(file.getInputStream());
             CSVParser parser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            
            for (CSVRecord record : parser) {
                try {
                    String studentEmail = record.get("StudentEmail");
                    String subject = record.get("Subject");
                    int value = Integer.parseInt(record.get("Value"));
                    LocalDate date = LocalDate.parse(record.get("Date"));
                    
                    Student student = studentRepo.findAll().stream()
                        .filter(s -> s.getEmail().equals(studentEmail))
                        .findFirst().orElse(null);
                    
                    if (student == null) { failed++; continue; }
                    
                    Grade grade = new Grade();
                    grade.setStudent(student);
                    grade.setSubject(subject);
                    grade.setValue(value);
                    grade.setDate(date);
                    grade.setStatus(GradeStatus.ACTIVE);
                    gradeRepo.save(grade);
                    
                    success++;
                } catch (Exception e) {
                    failed++;
                }
            }
        }
        return "Успешно: " + success + ", Ошибок: " + failed;
    }
}