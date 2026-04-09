package com.fundoonotes.controller;

import com.fundoonotes.batch.BatchConfig;
import com.fundoonotes.batch.NoteItemProcessor;
import com.fundoonotes.batch.NoteItemReader;
import com.fundoonotes.batch.NoteItemWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * BatchController - REST endpoint to trigger Excel import batch job
 *
 * Study note from doc:
 * "Upload the Excel file through an admin or utility endpoint.
 *  Expose batch status so the frontend can show progress or job results."
 *
 * POST /api/batch/import-notes
 * - Accepts: multipart Excel file (.xlsx)
 * - Triggers: importNotesJob Spring Batch job
 * - Returns: job execution status + jobId
 *
 * Excel format expected:
 * | title | description | userEmail |
 * | My Note | Some text | user@example.com |
 */
@RestController
@RequestMapping("/api/batch")
public class BatchController {

    private static final Logger log = LoggerFactory.getLogger(BatchController.class);

    private final JobLauncher jobLauncher;
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final NoteItemWriter noteItemWriter;

    public BatchController(JobLauncher jobLauncher,
                           JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           NoteItemWriter noteItemWriter) {
        this.jobLauncher = jobLauncher;
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.noteItemWriter = noteItemWriter;
    }

    /**
     * POST /api/batch/import-notes
     *
     * Upload an Excel file to trigger a Spring Batch note import job.
     * Each row in the Excel is read, validated, and saved as a Note.
     *
     * Unique JobParameters (timestamp) prevents "job already completed" conflict
     * when running the same file multiple times.
     */
    @PostMapping("/import-notes")
    public ResponseEntity<Map<String, Object>> importNotes(
            @RequestParam("file") MultipartFile file) {
        try {
            log.info("Batch import triggered — file: {} size: {} bytes",
                    file.getOriginalFilename(), file.getSize());

            // Build reader from uploaded file input stream
            NoteItemReader    reader    = new NoteItemReader(file.getInputStream());
            NoteItemProcessor processor = new NoteItemProcessor();

            // Build Job and Step dynamically with this reader
            BatchConfig config = new BatchConfig();
            Job job = config.importNotesJob(
                    jobRepository,
                    config.noteImportStep(jobRepository, transactionManager,
                            reader, processor, noteItemWriter));

            // Unique parameters per execution
            JobParameters params = new JobParametersBuilder()
                    .addLong("startTime", System.currentTimeMillis())
                    .addString("fileName", file.getOriginalFilename())
                    .toJobParameters();

            var execution = jobLauncher.run(job, params);

            log.info("Batch job completed — status: {} | jobId: {}",
                    execution.getStatus(), execution.getJobId());

            return ResponseEntity.ok(Map.of(
                    "status",    execution.getStatus().toString(),
                    "jobId",     execution.getJobId(),
                    "fileName",  file.getOriginalFilename(),
                    "message",   "Batch import completed successfully"
            ));

        } catch (Exception e) {
            log.error("Batch import failed: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "status",  "FAILED",
                    "message", "Batch import failed: " + e.getMessage()
            ));
        }
    }
}
