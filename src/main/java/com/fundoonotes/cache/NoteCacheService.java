package com.fundoonotes.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * NoteCacheService - demonstrates Spring Cache annotations on note operations
 *
 * Study note from doc:
 * "@Cacheable  : If value absent in cache, execute method and store result.
 *  @CachePut   : Always execute method and update cache with returned result.
 *  @CacheEvict : Remove old cache entries, useful after update or delete."
 *
 * Cache design for Fundoo Notes:
 * - Cache name "notes"      : stores individual note data by noteId
 * - Cache name "notes-list" : stores full note list per userId
 *
 * Cache hit/miss flow:
 * 1. Client calls getNoteById(1L)
 * 2. Spring checks Redis key "notes::1"
 * 3. HIT  → returns cached value instantly (no DB query)
 * 4. MISS → executes method, stores result in Redis, returns it
 *
 * Study note: Cache is a speed layer. DB is always source of truth.
 * Never remove DB write just because cache is present.
 */
@Service
public class NoteCacheService {

    private static final Logger log = LoggerFactory.getLogger(NoteCacheService.class);

    /**
     * @Cacheable - GET note by ID with caching
     *
     * First call  : DB query runs, result stored as Redis key "notes::<noteId>"
     * Second call : Redis hit, method body NOT executed, cached value returned
     *
     * key = "#noteId" → cache key is the noteId value
     */
    @Cacheable(value = "notes", key = "#noteId")
    public Map<String, Object> getCachedNote(Long noteId, Map<String, Object> noteData) {
        log.info("Cache MISS - fetching note from DB for noteId: {}", noteId);
        // In real NoteServiceImpl, this method would call noteRepository.findById
        // The result gets cached automatically after this return
        return noteData;
    }

    /**
     * @CachePut - UPDATE note and refresh cache
     *
     * Always executes method body (does not skip like @Cacheable)
     * After execution, stores updated result back in cache
     * Keeps cache consistent with DB after an update
     *
     * key = "#noteId" → updates the same cache key
     */
    @CachePut(value = "notes", key = "#noteId")
    public Map<String, Object> updateCachedNote(Long noteId, Map<String, Object> updatedData) {
        log.info("Cache PUT - updating note cache for noteId: {}", noteId);
        // Always runs → saves to DB and refreshes cache
        return updatedData;
    }

    /**
     * @CacheEvict - DELETE note and remove from cache
     *
     * Removes the cache entry for the given noteId
     * Next read for this noteId will go to DB (cache miss)
     *
     * allEntries = false → only evicts the specific noteId key
     */
    @CacheEvict(value = "notes", key = "#noteId")
    public void evictNoteCache(Long noteId) {
        log.info("Cache EVICT - removing note from cache for noteId: {}", noteId);
        // Cache entry removed; next request will hit DB
    }

    /**
     * @Caching - combined evict for note and note-list caches
     *
     * When a note is deleted, we evict:
     * 1. The specific note entry from "notes" cache
     * 2. The user's note list from "notes-list" cache
     *
     * allEntries=true on "notes-list" removes all cached lists for that user
     */
    @Caching(evict = {
            @CacheEvict(value = "notes", key = "#noteId"),
            @CacheEvict(value = "notes-list", allEntries = true)
    })
    public void evictNoteAndListCache(Long noteId) {
        log.info("Cache EVICT ALL - removing note {} and list cache on delete", noteId);
    }

    /**
     * @Cacheable on note list - cache all active notes for a user
     *
     * key = "#userId" → each user gets their own cached list
     * TTL = 10 min (configured in RedisConfig CacheManager)
     */
    @Cacheable(value = "notes-list", key = "#userId")
    public Object getCachedNoteList(Long userId, Object noteList) {
        log.info("Cache MISS - fetching note list from DB for userId: {}", userId);
        return noteList;
    }

    /**
     * Evict the entire notes-list cache (e.g., after create/delete note)
     */
    @CacheEvict(value = "notes-list", allEntries = true)
    public void evictAllNoteLists() {
        log.info("Cache EVICT ALL - clearing all notes-list cache entries");
    }
}
