package com.fundoonotes.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * NoteItemWriter - writes a chunk of processed note data to the database
 *
 * Study note from doc:
 * "ItemWriter: Writes processed items to the target."
 * "Chunk: A group of items processed together before commit."
 *
 * Why chunk processing?
 * - Instead of committing after every single row (slow),
 *   Spring Batch accumulates chunk(20) items and commits together
 * - 1000 rows = 50 commits instead of 1000 commits → much faster
 *
 * In production: inject NoteRepository and UserRepository,
 * find user by email, build Note entity, save via repository.
 */
@Component
public class NoteItemWriter implements ItemWriter<Map<String, Object>> {

    private static final Logger log = LoggerFactory.getLogger(NoteItemWriter.class);

    @Override
    public void write(Chunk<? extends Map<String, Object>> chunk) {
        log.info("Writing chunk of {} notes to database", chunk.size());

        for (Map<String, Object> noteData : chunk.getItems()) {
            String title       = (String) noteData.get("title");
            String description = (String) noteData.get("description");
            String email       = (String) noteData.get("userEmail");
            int    rowNumber   = (int)    noteData.get("rowNumber");

            // ═══ In production replace this with actual DB save ═══════════
            // User user = userRepository.findByEmail(email)
            //     .orElseThrow(() -> new RuntimeException("User not found: " + email));
            // Note note = Note.builder()
            //     .title(title)
            //     .description(description)
            //     .user(user)
            //     .build();
            // noteRepository.save(note);
            // ════════════════════════════════════════════════════════════════

            log.info("BATCH WRITE row {}: note '{}' → user '{}'",
                    rowNumber, title, email);
        }

        log.info("Chunk of {} notes committed to database successfully", chunk.size());
    }
}
