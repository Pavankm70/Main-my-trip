package com.makemytrip.makemytrip;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class AtlasConnectionTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void testAtlasConnection() {
        System.out.println("Testing connection to database: " + mongoTemplate.getDb().getName());
        Document pingResult = mongoTemplate.executeCommand(new Document("ping", 1));
        System.out.println("ATLAS PING RESULT: " + pingResult.toJson());
        assertNotNull(pingResult);
    }
}

