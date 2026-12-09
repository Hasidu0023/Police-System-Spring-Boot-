package com.example.policeadmin.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * If your existing project already initialises FirebaseApp / exposes a Firestore bean,
 * delete this class and reuse that bean instead.
 */
@Configuration
public class FirebaseConfig {

    @Bean
    public Firestore firestore(@Value("${firebase.credentials-path}") String credentialsPath) throws IOException {
        if (FirebaseApp.getApps().isEmpty()) {
            try (InputStream in = new FileInputStream(credentialsPath)) {
                FirebaseApp.initializeApp(FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(in))
                        .build());
            }
        }
        return FirestoreClient.getFirestore();
    }
}
