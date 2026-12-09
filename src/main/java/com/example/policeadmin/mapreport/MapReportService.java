package com.example.policeadmin.mapreport;

import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.*;
import com.example.policeadmin.mapreport.Errors.NotFoundException;
import com.example.policeadmin.mapreport.Errors.StorageException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

@Service
public class MapReportService {

    public static final String COLLECTION = "MapReports";
    private static final Pattern KEY = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    private final Firestore db;

    public MapReportService(Firestore db) {
        this.db = db;
    }

    public record CreateResult(MapReport report, boolean created) {}

    // ---------- operations ----------

    public List<MapReport> list() {
        List<MapReport> out = new ArrayList<>();
        for (QueryDocumentSnapshot d : await(() -> col().get().get())) {
            out.add(fromDoc(d));
        }
        // newest first; docs without createdAt go last
        out.sort(Comparator.comparing(MapReport::createdAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return out;
    }

    /** @param idempotencyKey optional; when given it becomes the Firestore document ID. */
    public CreateResult create(MapReportRequest req, String idempotencyKey) {
        validateSemantics(req);
        if (idempotencyKey != null && !KEY.matcher(idempotencyKey).matches()) {
            throw new IllegalArgumentException("Idempotency-Key must be 8-64 chars of A-Z a-z 0-9 _ -");
        }
        Timestamp now = Timestamp.now();
        Map<String, Object> data = toMap(req);
        data.put("createdAt", now);
        data.put("updatedAt", now);

        DocumentReference ref = idempotencyKey == null ? col().document() : col().document(idempotencyKey);
        try {
            if (idempotencyKey == null) {
                ref.set(data).get();
            } else {
                ref.create(data).get();   // fails with ALREADY_EXISTS on a replay
            }
            return new CreateResult(fromDoc(ref.get().get()), true);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof ApiException ae
                    && ae.getStatusCode().getCode() == StatusCode.Code.ALREADY_EXISTS) {
                return new CreateResult(fromDoc(await(() -> ref.get().get())), false);
            }
            throw new StorageException("Firestore write failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new StorageException("Interrupted", e);
        }
    }

    public void update(String id, MapReportRequest req) {
        validateSemantics(req);
        DocumentReference ref = col().document(id);
        DocumentSnapshot snap = await(() -> ref.get().get());
        if (!snap.exists()) throw new NotFoundException("Map report not found: " + id);
        Map<String, Object> data = toMap(req);
        data.put("updatedAt", Timestamp.now());   // createdAt untouched
        await(() -> ref.update(data).get());
    }

    public void delete(String id) {
        DocumentReference ref = col().document(id);
        DocumentSnapshot snap = await(() -> ref.get().get());
        if (!snap.exists()) throw new NotFoundException("Map report not found: " + id);
        await(() -> ref.delete().get());
    }

    /** Explicit Firestore reachability check used by /health?deep=true. */
    public void pingFirestore() {
        await(() -> col().limit(1).get().get(3, java.util.concurrent.TimeUnit.SECONDS));
    }

    // ---------- helpers ----------

    private CollectionReference col() {
        return db.collection(COLLECTION);
    }

    private void validateSemantics(MapReportRequest r) {
        try {
            LocalDate.parse(r.date());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("date is not a valid calendar date (yyyy-MM-dd)");
        }
    }

    private Map<String, Object> toMap(MapReportRequest r) {
        Map<String, Object> m = new HashMap<>();
        m.put("category", r.category());
        m.put("date", r.date());
        m.put("time", r.time());
        m.put("description", r.description().trim());
        m.put("latitude", r.latitude());
        m.put("longitude", r.longitude());
        return m;
    }

    private MapReport fromDoc(DocumentSnapshot d) {
        return new MapReport(
                d.getId(),
                d.getString("category"),
                d.getString("date"),
                d.getString("time"),
                d.getString("description"),
                num(d.get("latitude")),
                num(d.get("longitude")),
                inst(d.getTimestamp("createdAt")),
                inst(d.getTimestamp("updatedAt")));
    }

    private static double num(Object o) {
        if (o instanceof Number n) return n.doubleValue();
        if (o instanceof String s) {
            try { return Double.parseDouble(s); } catch (NumberFormatException ignored) { }
        }
        return Double.NaN;
    }

    private static Instant inst(Timestamp t) {
        return t == null ? null : t.toDate().toInstant();
    }

    private interface Call<T> { T run() throws Exception; }

    private static <T> T await(Call<T> c) {
        try {
            return c.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new StorageException("Interrupted", e);
        } catch (Exception e) {
            throw new StorageException("Firestore operation failed", e);
        }
    }
}
