package com.luc1fer.carnet_recettes.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Utilitaires pour les photos des plats. */
public final class PhotoHelper {

    private PhotoHelper() {
    }

    public static File photosDir(Context context) {
        File dir = new File(context.getFilesDir(), "photos");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /** Crée un fichier vide et retourne son Uri pour la caméra. */
    public static Uri createCameraUri(Context context, File target) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                target
        );
    }

    public static File newPhotoFile(Context context) {
        return new File(photosDir(context), "photo_" + System.currentTimeMillis() + ".jpg");
    }

    /** Copie le contenu d'un Uri (galerie) dans le dossier privé de l'application. */
    public static String copyFromUri(Context context, Uri uri) throws IOException {
        File target = newPhotoFile(context);
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(target)) {
            if (in == null) {
                throw new IOException("Impossible de lire l'image");
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        }
        return target.getAbsolutePath();
    }

    /** Charge une image redimensionnée (évite les OutOfMemory). */
    public static Bitmap loadBitmap(String path, int maxSizePx) {
        if (path == null) {
            return null;
        }
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        int sample = 1;
        int largest = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxSizePx > 0 && largest / sample > maxSizePx * 2) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeFile(path, options);
    }

    public static void deleteQuietly(String path) {
        if (path == null) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
