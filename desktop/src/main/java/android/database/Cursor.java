package android.database;

import java.io.Closeable;

/** The result of a query, read forward. In Java, so that Kotlin sees the same types as on Android (text and bytes may be null). */
public interface Cursor extends Closeable {
    int getCount();
    int getPosition();
    boolean moveToFirst();
    boolean moveToNext();
    boolean isNull(int i);
    String getString(int i);
    int getInt(int i);
    long getLong(int i);
    double getDouble(int i);
    byte[] getBlob(int i);
    @Override void close();
}
