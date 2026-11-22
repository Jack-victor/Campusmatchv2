package com.example.campusmatch.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sao chép ảnh người dùng chọn vào bộ nhớ riêng của app (thu nhỏ, xoay đúng chiều, bỏ EXIF/GPS).
 * Nhờ vậy ảnh không bị mất quyền đọc sau khi khởi động lại app như URI trả về từ GetContent.
 */
public final class ImageStore {

    public interface Callback {
        /** Chạy trên main thread; fileUri là URI file:// trỏ tới bản sao trong bộ nhớ app. */
        void onSaved(String fileUri);

        void onError();
    }

    private static final int MAX_SIDE_PX = 1600;
    private static final int JPEG_QUALITY = 88;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private ImageStore() {
    }

    public static void saveCopy(Context context, Uri source, String namePrefix, Callback callback) {
        final Context appContext = context.getApplicationContext();
        final Handler main = new Handler(Looper.getMainLooper());

        IO.execute(() -> {
            File dir = new File(appContext.getFilesDir(), "photos");
            File out = new File(dir, namePrefix + "_" + System.currentTimeMillis() + ".jpg");
            boolean ok = false;
            try {
                if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create photo dir");
                ok = writeScaledJpeg(appContext, source, out);
            } catch (IOException | SecurityException | OutOfMemoryError e) {
                ok = false;
            }

            if (ok) {
                final String uriString = Uri.fromFile(out).toString();
                main.post(() -> callback.onSaved(uriString));
            } else {
                //noinspection ResultOfMethodCallIgnored
                out.delete();
                main.post(callback::onError);
            }
        });
    }

    private static boolean writeScaledJpeg(Context context, Uri source, File out) throws IOException {
        // 1. Đọc kích thước để chọn hệ số thu nhỏ
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in == null) return false;
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false;

        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE_PX) {
            sample *= 2;
        }

        // 2. Giải mã thật
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bitmap;
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in == null) return false;
            bitmap = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bitmap == null) return false;

        // 3. Xoay theo EXIF (EXIF gốc không được ghi lại vào file mới)
        int rotation = 0;
        try (InputStream in = context.getContentResolver().openInputStream(source)) {
            if (in != null) {
                int orientation = new ExifInterface(in).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (orientation == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
                else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
                else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;
            }
        } catch (IOException ignored) {
            // Không đọc được EXIF thì giữ nguyên chiều ảnh
        }
        if (rotation != 0) {
            Matrix matrix = new Matrix();
            matrix.postRotate(rotation);
            Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (rotated != bitmap) bitmap.recycle();
            bitmap = rotated;
        }

        // 4. Ghi JPEG
        try (OutputStream os = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, os);
        } finally {
            bitmap.recycle();
        }
        return true;
    }
}
