package dev.viboard.app.input;

import java.util.Objects;

/** In-memory draft ownership survives pause, disconnect and a home skin change. */
public final class DraftSession<T> {
    private T host;
    private T origin;
    private boolean empty = true;
    private long revision;

    public void connect(T next) {
        host = next;
        revision++;
    }

    public void edited(boolean nowEmpty) {
        if (empty || nowEmpty) origin = nowEmpty ? null : host;
        empty = nowEmpty;
        revision++;
    }

    public boolean changedTarget() {
        return !empty && host != null && !Objects.equals(origin, host);
    }

    public long revision() {
        return revision;
    }
}
