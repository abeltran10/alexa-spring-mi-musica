package com.alexa.mimusica.beltran.dao;

import com.alexa.mimusica.beltran.model.Cancion;
import com.google.cloud.firestore.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@Repository
public class CancionDAO {

    private static final Logger log = LoggerFactory.getLogger(CancionDAO.class);

    private static final String FIELD_DISCO = "disco";
    private static final String FIELD_TITULO = "titulo";
    private static final String FIELD_PROPIETARIO = "propietario";

    private Firestore db;

    public CancionDAO(Firestore db) {
        this.db = Objects.requireNonNull(db, "Firestore client must not be null");
    }

    public List<Cancion> getCancionesByGrupo(String grupo) {
        if (grupo == null || grupo.isBlank()) {
            return List.of();
        }
        try {
            List<DocumentReference> refs = new ArrayList<>();
            db.collection(grupo).listDocuments().forEach(refs::add);
            if (refs.isEmpty()) {
                return List.of();
            }

            // Lectura por lotes en lugar de un .get().get() secuencial por documento
            List<ApiFuture<DocumentSnapshot>> futures = new ArrayList<>(refs.size());
            for (DocumentReference ref : refs) {
                futures.add(ref.get());
            }

            List<Cancion> canciones = new ArrayList<>(refs.size());
            for (ApiFuture<DocumentSnapshot> future : futures) {
                DocumentSnapshot doc = future.get();
                if (doc.exists()) {
                    Cancion cancion = doc.toObject(Cancion.class);
                    if (cancion != null) {
                        canciones.add(cancion);
                    }
                }
            }
            return canciones;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrumpida la lectura de canciones para el grupo '{}'", grupo, e);
            return List.of();
        } catch (ExecutionException e) {
            log.error("Error consultando Firestore para el grupo '{}'", grupo, e);
            return List.of();
        }
    }

    public List<Cancion> getCancionesByGrupoDisco(String grupo, String disco) {
        if (grupo == null || grupo.isBlank()) {
            return List.of();
        }
        Query query = db.collection(grupo);
        if (disco != null && !disco.isBlank()) {
            query = query.whereEqualTo(FIELD_DISCO, disco);
        }
        return executeQuery(query, "grupo=" + grupo + ", disco=" + disco);
    }

    public Cancion getCancionByAutorTituloDisco(String autor, String titulo, String disco) {
        if (autor == null || autor.isBlank() || titulo == null || titulo.isBlank()) {
            return null;
        }
        Query query = db.collection(autor).whereEqualTo(FIELD_TITULO, titulo);
        if (disco != null && !disco.isBlank()) {
            query = query.whereEqualTo(FIELD_DISCO, disco);
        }
        List<Cancion> resultados = executeQuery(query.limit(1), "autor=" + autor + ", titulo=" + titulo);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public List<Cancion> getPlaylistByUsuario(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            return List.of();
        }
        try {
            List<Cancion> playList = new ArrayList<>();
            for (CollectionReference collection : db.listCollections()) {
                QuerySnapshot snapshot = collection
                        .whereEqualTo(FIELD_PROPIETARIO, usuario)
                        .get()
                        .get();
                for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
                    Cancion cancion = doc.toObject(Cancion.class);
                    if (cancion != null) {
                        playList.add(cancion);
                    }
                }
            }
            Collections.sort(playList);
            return playList;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrumpida la consulta de playlist para el usuario '{}'", usuario, e);
            return List.of();
        } catch (ExecutionException e) {
            log.error("Error consultando playlist en Firestore para el usuario '{}'", usuario, e);
            return List.of();
        }
    }

    private List<Cancion> executeQuery(Query query, String context) {
        try {
            QuerySnapshot snapshot = query.get().get();
            List<Cancion> canciones = new ArrayList<>(snapshot.size());
            for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
                Cancion cancion = doc.toObject(Cancion.class);
                if (cancion != null) {
                    canciones.add(cancion);
                }
            }
            return canciones;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrumpida consulta Firestore ({})", context, e);
            return List.of();
        } catch (ExecutionException e) {
            log.error("Error ejecutando consulta Firestore ({})", context, e);
            return List.of();
        }
    }
}
