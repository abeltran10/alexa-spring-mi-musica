package com.alexa.mimusica.beltran.persistence;

import com.amazon.ask.attributes.persistence.PersistenceAdapter;
import com.amazon.ask.exception.PersistenceException;
import com.amazon.ask.model.RequestEnvelope;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;


@Repository
public class MyPersistenceAdapter implements PersistenceAdapter {

    private static final String COLLECTION_NAME = "persistencia";
    private static final String FALLBACK_DOCUMENT_ID = "datos";

    private final Firestore db;

    public MyPersistenceAdapter(Firestore db) {
        this.db = Objects.requireNonNull(db, "Firestore no puede ser nulo");
    }

    @Override
    public Optional<Map<String, Object>> getAttributes(RequestEnvelope envelope) throws PersistenceException {
        DocumentReference docRef = resolveDocument(envelope);
        DocumentSnapshot snapshot = await(docRef.get(), "Error al leer atributos de persistencia");

        if (!snapshot.exists()) {
            return Optional.empty();
        }

        Map<String, Object> data = snapshot.getData();
        return (data == null || data.isEmpty())
                ? Optional.empty()
                : Optional.of(new HashMap<>(data));
    }

    @Override
    public void saveAttributes(RequestEnvelope envelope, Map<String, Object> attributes) throws PersistenceException {
        DocumentReference docRef = resolveDocument(envelope);
        Map<String, Object> payload = (attributes == null) ? Map.of() : attributes;
        await(docRef.set(payload), "Error al guardar atributos de persistencia");
    }

    @Override
    public void deleteAttributes(RequestEnvelope envelope) throws PersistenceException {
        DocumentReference docRef = resolveDocument(envelope);
        DocumentSnapshot snapshot = await(docRef.get(), "Error al consultar atributos antes de borrar");

        if (!snapshot.exists()) {
            return;
        }

        Map<String, Object> currentData = snapshot.getData();
        if (currentData == null || currentData.isEmpty()) {
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        currentData.keySet().forEach(key -> updates.put(key, FieldValue.delete()));

        await(docRef.update(updates), "Error al borrar atributos de persistencia");
    }

    private DocumentReference resolveDocument(RequestEnvelope envelope) {
        String documentId = FALLBACK_DOCUMENT_ID;

        if (envelope != null
                && envelope.getContext() != null
                && envelope.getContext().getSystem() != null
                && envelope.getContext().getSystem().getUser() != null) {
            String userId = envelope.getContext().getSystem().getUser().getUserId();
            if (userId != null && !userId.isBlank()) {
                documentId = sanitizeDocumentId(userId);
            }
        }

        return db.collection(COLLECTION_NAME).document(documentId);
    }

    private String sanitizeDocumentId(String rawId) {
        // Evita '/' u otros caracteres problemáticos en IDs de documento de Firestore
        return rawId.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private <T> T await(ApiFuture<T> future, String errorMessage) throws PersistenceException {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PersistenceException(errorMessage + " (interrumpido)", e);
        } catch (ExecutionException e) {
            throw new PersistenceException(errorMessage, e.getCause() != null ? e.getCause() : e);
        }
    }
}