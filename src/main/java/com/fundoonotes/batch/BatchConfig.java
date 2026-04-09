package com.fundoonotes.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;

/**
 * BatchConfig - configures the Spring Batch Job and Step
 *
 * Study note from doc:
 * "Job     : The complete batch process.
 *  Step    : A phase inside the job.
 *  chunk(20) → read 20 items, process 20, write 20, commit → repeat."
 *
 * Job execution flow:
 * importNotesJob
 *   └── noteImportStep  [chunk = 20]
 *         ├── NoteItemReader    (reads Excel rows one by one)
 *         ├── NoteItemProcessor (validates + transforms each row)
 *         └── NoteItemWriter    (batch writes 20 at a time to DB)
 *
 * JobRepository: Spring Batch stores job execution metadata in DB
 * PlatformTransactionManager: manages DB transactions per chunk
 */
@Configuration
public class BatchConfig {

    private static final Logger log = LoggerFactory.getLogger(BatchConfig.class);

    /**
     * Define the batch Job.
     * Contains one step: noteImportStep.
     * JobRepository records job start/end/status in batch metadata tables.
     */
    public Job importNotesJob(JobRepository jobRepository, Step noteImportStep) {
        log.info("Building importNotesJob");
        return new JobBuilder("importNotesJob", jobRepository)
                .start(noteImportStep)
                .build();
    }

    /**
     * Define the Step with chunk-oriented processing.
     *
     * chunk(20, transactionManager):
     * - Read 20 NoteExcelRows from reader
     * - Process each through processor (invalid rows return null = skipped)
     * - Write valid chunk of up to 20 to DB via writer
     * - Commit transaction
     * - Repeat until reader returns null
     *
     * Generic types: <INPUT_TYPE, OUTPUT_TYPE>
     * <NoteExcelRow, Map<String,Object>>
     */
    public Step noteImportStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               NoteItemReader reader,
                               NoteItemProcessor processor,
                               NoteItemWriter writer) {
        return new StepBuilder("noteImportStep", jobRepository)
                .<NoteExcelRow, Map<String, Object>>chunk(20, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }
}
