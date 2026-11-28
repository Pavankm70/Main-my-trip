package com.makemytrip.makemytrip;

import com.mongodb.client.result.DeleteResult;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ControlledConnectivityTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void testControlledWorkflow() {
        System.out.println("=== 1. TESTING REPLICA SET CONNECTIVITY & AUTHENTICATION ===");
        Document pingResult = mongoTemplate.executeCommand(new Document("ping", 1));
        System.out.println("PING SUCCESS: " + pingResult.toJson());
        assertNotNull(pingResult);
        assertEquals(1, ((Number) pingResult.get("ok")).intValue());

        System.out.println("=== 2. TESTING PRIMARY DISCOVERY VIA HELLO COMMAND ===");
        Document helloResult = mongoTemplate.executeCommand(new Document("hello", 1));
        String primaryHost = helloResult.getString("primary");
        System.out.println("CLUSTER PRIMARY NODE: " + primaryHost);
        assertNotNull(primaryHost, "Primary node must be discovered");
        assertTrue(helloResult.getBoolean("isWritablePrimary", false) || helloResult.getBoolean("ismaster", false));

        System.out.println("=== 3. TESTING NORMAL READ WITH DEFAULT PRIMARY READ PREFERENCE ===");
        // Default read preference on MongoTemplate is Primary
        long probeCount = mongoTemplate.count(new Query(), "_connectivity_test_probe");
        System.out.println("PRIMARY READ SUCCESS: Document count before insert: " + probeCount);

        System.out.println("=== 4. TESTING WRITE OPERATION: INSERT ONE TEMPORARY DOCUMENT ===");
        String testCollectionName = "_connectivity_test_probe";
        String testId = "probe_" + UUID.randomUUID().toString();
        Document probeDoc = new Document("_id", testId)
                .append("testRun", "hotspot_controlled_verification")
                .append("timestamp", System.currentTimeMillis());

        mongoTemplate.insert(probeDoc, testCollectionName);
        System.out.println("WRITE SUCCESS: Inserted test document ID: " + testId);

        System.out.println("=== 5. TESTING VERIFICATION READ OF EXACT INSERTED DOCUMENT ===");
        Document retrievedDoc = mongoTemplate.findById(testId, Document.class, testCollectionName);
        assertNotNull(retrievedDoc, "Inserted test document must be readable");
        assertEquals("hotspot_controlled_verification", retrievedDoc.getString("testRun"));
        System.out.println("READ SUCCESS: Verified exact test document from primary");

        System.out.println("=== 6. CLEANING UP: DELETING ONLY THE TEMPORARY TEST DOCUMENT ===");
        Query deleteQuery = new Query(Criteria.where("_id").is(testId));
        DeleteResult deleteResult = mongoTemplate.remove(deleteQuery, testCollectionName);
        System.out.println("CLEANUP SUCCESS: Deleted test document count: " + deleteResult.getDeletedCount());
        assertEquals(1, deleteResult.getDeletedCount(), "Exactly one temporary document must be deleted");

        Document docAfterDelete = mongoTemplate.findById(testId, Document.class, testCollectionName);
        assertNull(docAfterDelete, "Test document must no longer exist after deletion");
        System.out.println("VERIFICATION: Collection retained; only test document removed.");
    }
}
