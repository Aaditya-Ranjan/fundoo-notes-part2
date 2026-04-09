package com.fundoonotes.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import java.util.HashMap;
import java.util.Map;

/**
 * NoteItemProcessor - validates and transforms each NoteExcelRow
 *
 * Study note from doc:
 * "ItemProcessor: Transforms or validates an item."
 * "Validate required fields like title, owner email."
 * "Log invalid rows separately."
 *
 * Returns null to SKIP an invalid row (Spring Batch skips null results automatically).
 * Returns Map<String,Object> for valid rows → passed to NoteItemWriter.
 *
 * Validation rules:
 * - title must not be blank
 * - userEmail must not be blank and must contain @
 */
public class NoteItemProcessor implements ItemProcessor<NoteExcelRow, Map<String, Object>> {

    private static final Logger log = LoggerFactory.getLogger(NoteItemProcessor.class);

    @Override
    public Map<String, Object> process(NoteExcelRow row) {
        log.debug("Processing row {}: title={}", row.getRowNumber(), row.getTitle());

        // Validate: title required
        if (row.getTitle() == null || row.getTitle().isBlank()) {
            log.warn("SKIP row {} — title is empty", row.getRowNumber());
            return null; // null → Spring Batch skips this item
        }

        // Validate: userEmail required
        if (row.getUserEmail() == null || row.getUserEmail().isBlank()) {
            log.warn("SKIP row {} — userEmail is empty", row.getRowNumber());
            return null;
        }

        // Validate: userEmail format
        if (!row.getUserEmail().contains("@")) {
            log.warn("SKIP row {} — invalid email: {}", row.getRowNumber(), row.getUserEmail());
            return null;
        }

        // Transform valid row → processable map for writer
        Map<String, Object> noteData = new HashMap<>();
        noteData.put("title",       row.getTitle());
        noteData.put("description", row.getDescription() != null ? row.getDescription() : "");
        noteData.put("userEmail",   row.getUserEmail().toLowerCase().trim());
        noteData.put("rowNumber",   row.getRowNumber());

        log.info("Row {} valid → title: '{}' | email: '{}'",
                row.getRowNumber(), row.getTitle(), row.getUserEmail());
        return noteData;
    }
}
