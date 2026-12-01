package com.app.pagetime.helper;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.app.pagetime.BuildConfig;
import com.app.pagetime.R;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.FileUtil;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.apachecommons.FilenameUtils;


import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Objects;

public class StorageUtils {
    private static final String TAG = StorageUtils.class.getSimpleName();
    private static StorageUtils mInstance;
    private final Context context;
    private String appDirectory;
    public static final String IMG_SENT_PATH = "Images/Sent/";
    public static final String IMG_PROFILE_PATH = "Images/Profile/";
    public static final String IMG_HOME_PATH = "Images/";
    public static final String IMG_BANNER_PATH = "Images/Banner/";
    public static final String IMG_THUMBNAIL_PATH = "Images/.thumbnails/";
    public static final String VIDEO_CACHE_DIR = "video-cache";

    public StorageUtils(Context context) {
        this.context = context;
        appDirectory = "/" + context.getString(R.string.app_name);
    }

    public static StorageUtils getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new StorageUtils(context);
        }
        return mInstance;
    }
/*

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void makeNoMedia(@NonNull final String dir) {
        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();

        contentValues.put(MediaStore.MediaColumns.TITLE, MediaStore.MEDIA_IGNORE_FILENAME);
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MEDIA_IGNORE_FILENAME);
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, dir);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");

        final Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

        final Uri target = resolver.insert(collection, contentValues);

        try (ParcelFileDescriptor pfd = new ParcelFileDescriptor(resolver.openFileDescriptor(target, "w"));
             FileOutputStream outputStream = new FileOutputStream(pfd.getFileDescriptor())) {
            outputStream.flush();
            //   Timber.d("Gallery: .nomedia created at " + dir);
            Log.d(TAG, "makeNoMedia: " + dir);
        } catch (IOException e) {
            // Timber.e(e);
            Log.d(TAG, "makeNoMedia: " + e.toString());

        }
    }
*/

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void makeNoMedia(@NonNull final String dir) {
        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();

        contentValues.put(MediaStore.MediaColumns.TITLE, MediaStore.MEDIA_IGNORE_FILENAME);
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, MediaStore.MEDIA_IGNORE_FILENAME);
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, dir);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE,"image/jpeg");

        final Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

        final Uri target = resolver.insert(collection, contentValues);

        try (ParcelFileDescriptor pfd = new ParcelFileDescriptor(resolver.openFileDescriptor(target, "w"));
             FileOutputStream outputStream = new FileOutputStream(pfd.getFileDescriptor())) {
            outputStream.flush();
            //   Timber.d("Gallery: .nomedia created at " + dir);
            Log.d(TAG, "makeNoMedia: "+dir);
        } catch (IOException e) {
            // Timber.e(e);
            Log.d(TAG, "makeNoMedia: "+e.toString());

        }
    }


    /* public Uri saveToSDCard(Bitmap bitmap, String from, String fileName) {
        fileName = getFileName(fileName);

        String path = getPath(from);

        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();
        Uri outUri;

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.TITLE, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + path);
            contentValues.put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis());
            contentValues.put(MediaStore.MediaColumns.DATE_TAKEN, System.currentTimeMillis());
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);

            if (Objects.equals(from, Constants.TAG_SENT) && !containsNoMedia(Environment.DIRECTORY_PICTURES + path)) {
                makeNoMedia(Environment.DIRECTORY_PICTURES + path);
            }

            Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

            outUri = resolver.insert(collection, contentValues);

            try {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                InputStream inputStream = new ByteArrayInputStream(stream.toByteArray());

                ParcelFileDescriptor pfd = resolver.openFileDescriptor(outUri, "w");
                boolean saved = FileUtil.copyFile(inputStream, new FileOutputStream(pfd.getFileDescriptor()));
                //Timber.i("Save: %s", outUri.getPath());
            } catch (IOException | NullPointerException e) {
                e.printStackTrace();
                //   Timber.e("Save: failed %s", e.getMessage());
            }

            contentValues.clear();
            contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(outUri, contentValues, null, null);
            return outUri;
        } else {
            // for API 28 and below (in progress)

            File sdcard = null;
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                sdcard = context.getExternalCacheDir();
            } else {
                sdcard = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            }


            File folder = new File(sdcard.getAbsoluteFile(), path);
            if (from.equals(Constants.TAG_SENT)) {
                if (!folder.exists()) folder.mkdirs();
               *//* File noMediaFile = new File(folder.getAbsoluteFile(), ".nomedia");
                try {
                    if (!noMediaFile.exists()) {
                        noMediaFile.createNewFile();
                    }
                } catch (IOException e) {
                    Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                    e.printStackTrace();
                }*//*
            } else {
                folder.mkdirs();
            }

            File file = new File(folder.getAbsoluteFile(), fileName);
            if (file.exists())
                file.delete();

            try {
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                out.flush();
                out.close();
                refreshGallery(file);
                return createImageUri(from, file.getAbsolutePath());
            } catch (Exception e) {
                Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return null;
    }*/
    public Uri saveToSDCard(Bitmap bitmap, String from, String fileName) {
        fileName = getFileName(fileName);

        String path = getPath(from);

        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();
        Uri outUri;

        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.TITLE, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + path);
            contentValues.put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis());
            contentValues.put(MediaStore.MediaColumns.DATE_TAKEN, System.currentTimeMillis());
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q)
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 1);

            if (Objects.equals(from, Constants.TAG_SENT) && !containsNoMedia(Environment.DIRECTORY_PICTURES + path)) {
                makeNoMedia(Environment.DIRECTORY_PICTURES + path);
            }

            Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);

            outUri = resolver.insert(collection, contentValues);

            try {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                InputStream inputStream = new ByteArrayInputStream(stream.toByteArray());

                ParcelFileDescriptor pfd = resolver.openFileDescriptor(outUri, "w");
                boolean saved = FileUtil.copyFile(inputStream, new FileOutputStream(pfd.getFileDescriptor()));
                //Timber.i("Save: %s", outUri.getPath());
            } catch (IOException | NullPointerException e) {
                e.printStackTrace();
                //   Timber.e("Save: failed %s", e.getMessage());
            }

            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                contentValues.clear();
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                resolver.update(outUri, contentValues, null, null);
            }
            return outUri;
        } else {
            // for API 28 and below (in progress)

            File sdcard = null;
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                sdcard = context.getExternalCacheDir();
            }else{
                sdcard = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            }


            File folder = new File(sdcard.getAbsoluteFile(), path);
            if (from.equals(Constants.TAG_SENT)) {
                if (!folder.exists()) folder.mkdirs();
               /* File noMediaFile = new File(folder.getAbsoluteFile(), ".nomedia");
                try {
                    if (!noMediaFile.exists()) {
                        noMediaFile.createNewFile();
                    }
                } catch (IOException e) {
                    Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                    e.printStackTrace();
                }*/
            } else {
                folder.mkdirs();
            }

            File file = new File(folder.getAbsoluteFile(), fileName);
            if (file.exists())
                file.delete();

            try {
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                out.flush();
                out.close();
                refreshGallery(file);
                return createImageUri(from, file.getAbsolutePath());
            } catch (Exception e) {
                Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return null;
    }
   /*
    public Uri getImageUri(String from, String fileName) {
        fileName = getFileName(fileName);
        Uri imageUri = null;
        String path = getPath(from);

        ContentResolver resolver = context.getContentResolver();

        Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        final String selection;
        final String[] selectionArgs;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " +
                    MediaStore.MediaColumns.RELATIVE_PATH + "=?";
            selectionArgs = new String[]{fileName, Environment.DIRECTORY_PICTURES + path};
        } else {
            path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + path;
            selection = MediaStore.MediaColumns.DATA + "=?";
            selectionArgs = new String[]{path + fileName};
        }
        try (Cursor c = resolver.query(collection, null, selection, selectionArgs, null)) {
            if (c.moveToFirst()) {
                imageUri = ContentUris.withAppendedId(collection, c.getLong(c.getColumnIndex(MediaStore.MediaColumns._ID)));
                //  Timber.d("Check file: exists %s %s", fileName, imageUri);
            } else {
                //   Timber.d("Check file: not found %s", (Object) selectionArgs);
            }
        } catch (Exception e) {
            //  Timber.e(e);
        }
        return imageUri;
    }
*/

    public Uri getImageUri(String from, String fileName) {
        fileName = getFileName(fileName);
        Uri imageUri = null;
        String path = getPath(from);

        ContentResolver resolver = context.getContentResolver();

        Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                ? MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        final String selection;
        final String[] selectionArgs;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " +
                    MediaStore.MediaColumns.RELATIVE_PATH + "=?";
            selectionArgs = new String[]{fileName, Environment.DIRECTORY_PICTURES + path};
        } else {
            path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + path;
            selection = MediaStore.MediaColumns.DATA + "=?";
            selectionArgs = new String[]{path + fileName};
        }
        try (Cursor c = resolver.query(collection, null, selection, selectionArgs, null)) {
            if (c.moveToFirst()) {
                imageUri = ContentUris.withAppendedId(collection, c.getLong(c.getColumnIndex(MediaStore.MediaColumns._ID)));
                //  Timber.d("Check file: exists %s %s", fileName, imageUri);
            } else {
                //   Timber.d("Check file: not found %s", (Object) selectionArgs);
            }
        } catch (Exception e) {
            //  Timber.e(e);
        }
        return imageUri;
    }


    public Uri getAudioUri(String from, String fileName) {
        fileName = getFileName(fileName);
        if (!fileName.endsWith(".mp3")) {
            fileName = fileName + ".mp3";
        }
        Log.d(TAG, "getAudioUri: " + fileName);
        Uri audioUri = null;
        String path = getPath(from);
        ContentResolver resolver = context.getContentResolver();

        if (from.equals(Constants.TAG_AUDIO_RECEIVE)) {
            Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ? MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
                    : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
            final String selection;
            final String[] selectionArgs;
            // which image properties are we querying
            String[] projection = new String[]{
                    MediaStore.Audio.Media._ID
            };
            selection = MediaStore.Audio.Media.DISPLAY_NAME + " =? AND " +
                    MediaStore.Audio.Media.RELATIVE_PATH + "=?";
            selectionArgs = new String[]{fileName, Environment.DIRECTORY_MUSIC + path};
            int columnIndexID;
            Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null);
            if (cursor != null) {
                columnIndexID = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                if (cursor.moveToFirst()) {
                    long imageId = cursor.getLong(columnIndexID);
                    audioUri = ContentUris.withAppendedId(
                            collection, imageId);
                }
                cursor.close();
            }
            audioUri = checkValidUri(audioUri) ? audioUri : null;
            Log.d(TAG, "getAudioUri: " + audioUri);
        } else {
            File audioFile = getAudioFile(from, fileName);
            if (audioFile != null && audioFile.exists()) {
                audioUri = getUriFromFile(audioFile);
            }
        }
        return audioUri;
    }

    private boolean checkValidUri(Uri uri) {
        if (uri == null) return false;
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            inputStream.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getExtension(Uri uri) {
        String extension;

        //Check uri format to avoid null
        if (uri.getScheme().equals(ContentResolver.SCHEME_CONTENT)) {
            //If scheme is a content
            final MimeTypeMap mime = MimeTypeMap.getSingleton();
            extension = mime.getExtensionFromMimeType(context.getContentResolver().getType(uri));
        } else {
            //If scheme is a File
            //This will replace white spaces with %20 and also other special characters. This will avoid returning null values on file name with spaces and special characters.
            extension = MimeTypeMap.getFileExtensionFromUrl(getUriFromFile(new File(uri.getPath())).toString());

        }
        Log.d(TAG, "getExtension: " + extension);
        return extension;
    }

    public String getExtension(String filePath) {
        int strLength = filePath.lastIndexOf(".");
        if (strLength > 0)
            return filePath.substring(strLength + 1).toLowerCase();
        return null;
    }
/*


    public Uri createImageUri(String from, String filePath) {
        Uri imageUri = getImageUri(from, getFileName(filePath));
        if (imageUri == null) {
            // create a new uri
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                imageUri = Uri.fromFile(new File(filePath));
            } else {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();

                final String fileName = getFileName(filePath);
                final String path = getPath(from);
                Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

                values.put(MediaStore.MediaColumns.TITLE, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis());
                values.put(MediaStore.MediaColumns.DATA, filePath);

                imageUri = resolver.insert(collection, values);
            }
        }
        return imageUri;
    }
*/


    public Uri createImageUri(String from, String filePath) {
        Uri imageUri = getImageUri(from, getFileName(filePath));
        if (imageUri == null) {
            // create a new uri
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                imageUri = Uri.fromFile(new File(filePath));
            } else {
                ContentResolver resolver = context.getContentResolver();
                ContentValues values = new ContentValues();

                final String fileName = getFileName(filePath);
                final String path = getPath(from);
                Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

                values.put(MediaStore.MediaColumns.TITLE, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                values.put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis());
                values.put(MediaStore.MediaColumns.DATA, filePath);

                imageUri = resolver.insert(collection, values);
            }
        }
        return imageUri;
    }


    private String getFileName(String url) {
        String imgSplit = url;
        int endIndex = imgSplit.lastIndexOf("/");
        if (endIndex != -1) {
            imgSplit = imgSplit.substring(endIndex + 1);
        }
        return imgSplit;
    }

    public Uri saveFileInStorageV10(File srcFile, String fileName, String from, String fileType) {
        Uri savedUri = null;
        Uri mediaContentUri = null;
        ContentValues values = null;
        Log.d(TAG, "saveFileInStorageV10: " + fileName);
        switch (fileType) {
            case Constants.TAG_IMAGE:
                mediaContentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                values = getContentValues(context, from, fileName, "image/*");
                break;
            case Constants.TAG_AUDIO:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    mediaContentUri = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
                } else {
                    mediaContentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }
                values = getContentValues(context, from, fileName, "audio/*");
                break;
            case Constants.TAG_VIDEO:
                mediaContentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                values = getContentValues(context, from, fileName, "video/mp4");
                break;
            case Constants.TAG_DOCUMENT:
                mediaContentUri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL);
                values = getContentValues(context, from, fileName, getMimeType(srcFile.getAbsolutePath()));
                break;
            default:
                break;
        }

        savedUri = context.getContentResolver().insert(mediaContentUri, values);
        ParcelFileDescriptor pfd = null;
        try {
            pfd = context.getContentResolver().openFileDescriptor(savedUri, "w");
            FileInputStream inputStream = new FileInputStream(srcFile);
            boolean saved = FileUtil.copyFile(inputStream, new FileOutputStream(pfd.getFileDescriptor()));
            Log.d(TAG, "saveFileInStorageV10: " + savedUri);
            switch (fileType) {
                case Constants.TAG_VIDEO: {
                    values.put(MediaStore.Video.Media.IS_PENDING, 0);
                }
                break;
                case Constants.TAG_AUDIO: {
                    values.put(MediaStore.Audio.Media.IS_PENDING, 0);
                }
                break;
                case Constants.TAG_DOCUMENT: {
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                }
                break;
                default:
                    values.put(MediaStore.Images.Media.IS_PENDING, 0);
                    break;
            }
            context.getContentResolver().update(savedUri, values, null, null);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return savedUri;
    }

    public ContentValues getContentValues(Context mContext, String from, String
            fileName, String mimeType) {
        String directory = "";
        ContentValues values = new ContentValues();
        switch (from) {
            case Constants.TAG_VIDEO: {
                directory = Environment.DIRECTORY_MOVIES + getPath(from);
                values.put(MediaStore.Video.Media.TITLE, fileName);
                values.put(MediaStore.Video.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Video.Media.MIME_TYPE, mimeType);
                values.put(MediaStore.Video.Media.DATE_ADDED, System.currentTimeMillis() / 1000);
                values.put(MediaStore.Video.Media.RELATIVE_PATH, directory);
                values.put(MediaStore.Video.Media.IS_PENDING, 1);
            }
            break;
            case Constants.TAG_AUDIO_RECEIVE: {
                directory = Environment.DIRECTORY_MUSIC + getPath(from);
                values.put(MediaStore.Audio.Media.TITLE, fileName);
                values.put(MediaStore.Audio.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Audio.Media.MIME_TYPE, mimeType);
                values.put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis() / 1000);
                values.put(MediaStore.Audio.Media.RELATIVE_PATH, directory);
                values.put(MediaStore.Audio.Media.IS_PENDING, 1);
            }
            break;
            case Constants.TAG_AUDIO_SENT: {
                directory = Environment.DIRECTORY_MUSIC + getPath(from);
                values.put(MediaStore.Audio.Media.TITLE, fileName);
                values.put(MediaStore.Audio.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Audio.Media.MIME_TYPE, mimeType);
                values.put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis() / 1000);
                values.put(MediaStore.Audio.Media.RELATIVE_PATH, directory);
                values.put(MediaStore.Audio.Media.IS_PENDING, 1);
            }
            break;
            case Constants.TAG_DOCUMENT: {
                directory = Environment.DIRECTORY_DOCUMENTS + getPath(from);
                values.put(MediaStore.MediaColumns.TITLE, fileName);
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
                values.put(MediaStore.MediaColumns.DATE_ADDED, System.currentTimeMillis() / 1000);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, directory);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
            }
            break;
            default:
                directory = Environment.DIRECTORY_PICTURES + getPath(from);
                values.put(MediaStore.Files.FileColumns.TITLE, fileName);
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, mimeType);
                values.put(MediaStore.Files.FileColumns.DATE_ADDED, System.currentTimeMillis() / 1000);
                values.put(MediaStore.Images.Media.RELATIVE_PATH, directory);
                values.put(MediaStore.Images.Media.IS_PENDING, 1);
                break;
        }
        return values;
    }


    public Uri saveToSDCard(File srcFile, String from, String fileName) {
        fileName = getFileName(fileName);

        String path = getPath(from);

        ContentResolver resolver = context.getContentResolver();
        ContentValues contentValues = new ContentValues();
        Uri savedUri = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.Audio.Media.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.Audio.Media.TITLE, fileName);
            contentValues.put(MediaStore.Audio.Media.MIME_TYPE, "audio/*");
            contentValues.put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + path);
            contentValues.put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis());
            contentValues.put(MediaStore.Audio.Media.DATE_TAKEN, System.currentTimeMillis());
            contentValues.put(MediaStore.Audio.Media.IS_PENDING, 1);
            Uri collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            try {
                savedUri = context.getContentResolver().insert(collection, contentValues);
                if (savedUri != null) {
                    ParcelFileDescriptor pfd;
                    try {
                        pfd = context.getContentResolver().openFileDescriptor(savedUri, "w");
                        FileOutputStream out = new FileOutputStream(pfd.getFileDescriptor());
                        InputStream in = new FileInputStream(srcFile);
                        byte[] buf = new byte[8192];
                        int len;
                        while ((len = in.read(buf)) > 0) {
                            out.write(buf, 0, len);
                        }
                        out.close();
                        in.close();
                        pfd.close();
//            contentValues.clear();
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        resolver.update(savedUri, contentValues, null, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } catch (NullPointerException e) {
                e.printStackTrace();
                //   Timber.e("Save: failed %s", e.getMessage());
            }
            Log.d(TAG, "saveUriInStorageV10: " + savedUri);
        }
        return savedUri;
    }

    private Uri getAudioUriFromName(String displayName, String from) {
        String relativePath = Environment.DIRECTORY_MUSIC + getPath(from);
        Uri returnUri = null;
        // which image properties are we querying
        String[] projection = new String[]{
                MediaStore.Audio.Media._ID
        };
        Uri collection;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
        } else {
            collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        }
        Log.d(TAG, "getAudioUriFromName: " + relativePath);
        String selection = MediaStore.Audio.Media.RELATIVE_PATH + " ==? AND " +
                MediaStore.Audio.Media.DISPLAY_NAME + " == ?";
        String[] selectionArgs = new String[]{relativePath, displayName};
        ContentResolver resolver = context.getContentResolver();
        Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null);
        int columnIndexID;
        if (cursor != null) {
            columnIndexID = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
            if (cursor.moveToFirst()) {
                long imageId = cursor.getLong(columnIndexID);
                returnUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, imageId);
            }
            cursor.close();
        }
        if (returnUri != null) {
            Log.d(TAG, "getAudioUriFromName: " + returnUri.getPath());
        }
        return returnUri;
    }


/*
    public File saveToSDCard(Bitmap bitmap, String from, String fileName) {
        File sdcard = Environment.getExternalStorageDirectory();

        String path = "";
        switch (from) {
            case Constants.TAG_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent";
                break;
            case Constants.TAG_RECEIVED:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images";
                break;
            case "profile":
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile";
                break;
            case Constants.TAG_THUMBNAIL:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                break;
            default:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images";
                break;
        }

        File folder = new File(sdcard.getAbsoluteFile(), path);
        if (from.equals(Constants.TAG_SENT)) {
            if (!folder.exists()) folder.mkdirs();
            File noMediaFile = new File(folder.getAbsoluteFile(), ".nomedia");
            try {
                if (!noMediaFile.exists()) {
                    noMediaFile.createNewFile();
                }
            } catch (IOException e) {
                Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            folder.mkdirs();
        }

        File file = new File(folder.getAbsoluteFile(), fileName);
        if (file.exists())
            file.delete();

        Log.d(TAG, "saveToSDCard: "+file.getAbsolutePath());


            try {
                FileOutputStream out = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
                out.flush();
                out.close();
                refreshGallery(file);
                return file;
            } catch (Exception e) {
                Logging.e(TAG, "saveToSDCard: " + e.getMessage());
                e.printStackTrace();
            }

        return null;
    }
*/


    @RequiresApi(api = Build.VERSION_CODES.Q)
    private boolean containsNoMedia(@NonNull final String dir) {
        ContentResolver resolver = context.getContentResolver();
        final String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " +
                MediaStore.MediaColumns.TITLE + "=?";
        final String[] selectionArgs = new String[]{dir, MediaStore.MEDIA_IGNORE_FILENAME};
        final Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
        try (Cursor c = resolver.query(collection,
                null, selection, selectionArgs, null)) {
            if (c.moveToFirst()) {
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            //   Timber.e(e);
            return false;
        }
    }


    public void refreshGallery(File file) {

        try {
            final Intent scanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            final Uri contentUri = Uri.fromFile(file);
            scanIntent.setData(contentUri);
            context.sendBroadcast(scanIntent);
            MediaScannerConnection.scanFile(context, new String[]{file.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener() {
                @Override
                public void onScanCompleted(String path, Uri uri) {
                    Logging.i(TAG, "Finished scanning " + file.getAbsolutePath());
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String saveThumbNail(Bitmap bitmap, String filename) {
        String stored = "";

        String path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails";

        File sdcard;
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            sdcard = context.getExternalCacheDir();
        } else
            sdcard = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);

        File folder = new File(sdcard.getAbsoluteFile(), path);
        folder.mkdirs();

        File nomediaFile = new File(folder.getAbsoluteFile(), ".nomedia");
        try {
            if (!nomediaFile.exists()) {
                nomediaFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        File file = new File(folder.getAbsoluteFile(), filename);
        if (file.exists())
            return file.getPath();

        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
            out.flush();
            out.close();
            stored = "success";
        } catch (Exception e) {
            e.printStackTrace();
        }
        return file.getPath();
    }


    public boolean saveToGallery(Bitmap bitmap, @NonNull String name, String from) throws IOException {
        Log.d(TAG, "onActivityResult: " + bitmap);
        boolean saved;
        OutputStream fos;
        File image = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            contentValues.put(MediaStore.MediaColumns.TITLE, name);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
            contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES +
                    getPath(from));
            Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            fos = resolver.openOutputStream(imageUri);
            Log.d(TAG, "saveToGallery: " + fos.toString());
        } else {
            String imagesDir;
            if (from != null && from.equals("QRCode")) {
                imagesDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES).toString() + getPath(from);
            } else {
                imagesDir = Environment.getExternalStorageDirectory().toString() + File.separator
                        + getChildDir("");
            }
            File file = new File(imagesDir);
            boolean isDir = false;
            if (!file.exists()) {
                isDir = file.mkdirs();
            }
            image = new File(imagesDir, name);
            if (!image.exists()) {
                image.createNewFile();
            }
            fos = new FileOutputStream(image);
        }
        saved = bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        fos.flush();
        fos.close();
        if (saved && image != null) {
            refreshGallery(image);
        }
        Log.d(TAG, "saveToGallery: " + saved);
        return saved;
    }

    /*  public boolean checkIfImageExists(String from, String imageName) {
          if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
              return getImage(from, imageName).exists();
          } else {
              return getImageUri(from, imageName) != null;
          }
  
      }*/
    public boolean checkIfImageExists(String from, String imageName) {
        if(Build.VERSION.SDK_INT == Build.VERSION_CODES.Q){
            return getImage(from,imageName).exists();
        }else{
            return getImageUri(from, imageName) != null;
        }

    }



    // url = file path or whatever suitable URL you want.
    public static String getMimeType(String url) {
        String type = null;
        String extension = MimeTypeMap.getFileExtensionFromUrl(url);
        if (extension != null) {
            type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        }
        return type;
    }
    /*
    
        public File getImage(String from, String imageName) {
            File mediaImage = null;
            try {
    //            File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                File root = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    root = context.getExternalCacheDir();
                } else {
                    root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                }
    
                //    File myDir = new File(root);
                if (!root.exists())
                    return null;
    
                String path = "";
                switch (from) {
                    case Constants.TAG_SENT:
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                        break;
                    case "profile":
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                        break;
                    case Constants.TAG_THUMBNAIL:
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                        break;
    
                    case Constants.TAG_AUDIO_SENT:
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                        break;
    
                    case Constants.TAG_AUDIO_RECEIVE:
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                        break;
    
                    default:
                        path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                        break;
                }
                mediaImage = new File(root.getPath() + path + FilenameUtils.getName(imageName));
            } catch (Exception e) {
                e.printStackTrace();
            }
            return mediaImage;
        }
    */
    public File getImage(String from, String imageName) {
        File mediaImage = null;
        try {
//            File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            File root = null;
            if(Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
                root = context.getExternalCacheDir();
            }else{
                root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            }

            //    File myDir = new File(root);
            if (!root.exists())
                return null;

            String path = "";
            switch (from) {
                case Constants.TAG_SENT:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                    break;
                case "profile":
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                    break;
                case Constants.TAG_THUMBNAIL:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                    break;

                case Constants.TAG_AUDIO_SENT:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                    break;

                case Constants.TAG_AUDIO_RECEIVE:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                    break;

                default:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                    break;
            }
            mediaImage = new File(root.getPath() + path + FilenameUtils.getName(imageName));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mediaImage;
    }



    public File getAudioFile(String from, String imageName) {
        File mediaImage = null;
        try {
//            File root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            File root = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                root = getRootDir(context);
            } else {
                root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC);
            }

            //    File myDir = new File(root);
            if (!root.exists())
                return null;

            String path = "";
            path = getPath(from);
            mediaImage = new File(root.getPath() + path + FilenameUtils.getName(imageName));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mediaImage;
    }


    public File getFileSavePath(String from) {
        return new File(getRootDir(context) + getChildDir(from));
    }

    public File getRootDir(Context context) {
        File mDataDir = null;
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            mDataDir = ContextCompat.getExternalFilesDirs(context, null)[0];
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        } else {
            mDataDir = context.getFilesDir();
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        }
//        Log.i(TAG, "getAppDataDir: " + mDataDir);
        return new File(mDataDir.getAbsolutePath());
    }

    public File getCacheDir(Context context) {
        File mDataDir = null;
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            mDataDir = ContextCompat.getExternalCacheDirs(context)[0];
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        } else {
            mDataDir = context.getCacheDir();
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        }
//        Log.i(TAG, "getAppDataDir: " + mDataDir);
        return new File(mDataDir.getAbsolutePath());
    }

    public String getChildDir(String from) {
        String path;
        switch (from) {
            case "sent":
                path = appDirectory + IMG_SENT_PATH;
                break;
            case "profile":
                path = appDirectory + IMG_PROFILE_PATH;
                break;
            case "banner":
                path = appDirectory + IMG_BANNER_PATH;
                break;
            default:
                path = appDirectory + IMG_HOME_PATH;
                break;
        }
        return path;
    }

    public File getTempFile(Context context, String fileName) {
        File mDataDir = null;
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            mDataDir = ContextCompat.getExternalCacheDirs(context)[0];
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        } else {
            mDataDir = context.getCacheDir();
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
        }
        Logging.i(TAG, "getTempFile: " + mDataDir);
        return new File(mDataDir.getPath() + File.separator + fileName);
    }

    public File saveToAppDir(Bitmap bitmap, String from, String filename) {
        boolean stored = false;
        File sdcard = getRootDir(context);
        String path = getChildDir(from);

        File folder = new File(sdcard.getAbsoluteFile(), path);
        if (!folder.exists())
            folder.mkdir();

        File file = new File(folder.getAbsoluteFile(), filename);
        if (file.exists())
            stored = true;

        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
            stored = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stored ? file : null;
    }

    public File saveToCacheDir(Bitmap bitmap, String filename) {
        boolean stored = false;
        File mDataDir = null;
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            mDataDir = ContextCompat.getExternalCacheDirs(context)[0];
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
            Log.i(TAG, "saveToCacheDir: " + mDataDir);
        } else {
            mDataDir = context.getCacheDir();
            if (!mDataDir.exists()) {
                mDataDir.mkdirs();
            }
            Log.i(TAG, "saveToCacheDire: " + mDataDir);
        }

        File file = new File(mDataDir.getAbsoluteFile(), filename);
        if (file.exists())
            stored = true;
        Log.i(TAG, "saveToCacheDirec: " + file);

        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();
            stored = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stored ? file : null;
    }

    public void deleteCacheDir() {
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            for (File externalCacheDir : ContextCompat.getExternalCacheDirs(context)) {
                if (externalCacheDir.listFiles() != null) {
                    for (File file : externalCacheDir.listFiles()) {
                        if (!file.getName().equals(VIDEO_CACHE_DIR)) {
                            file.delete();
                        }
                    }
                }
            }
        } else {
            File mDataDir = null;
            mDataDir = context.getCacheDir();
            if (mDataDir.exists() && mDataDir.listFiles() != null)
                for (File file : mDataDir.listFiles()) {
                    if (!file.getName().equals(VIDEO_CACHE_DIR)) {
                        file.delete();
                    }
                }
        }
    }

    public void clearVideoCache() {
        if (Environment.getExternalStorageState().equalsIgnoreCase(Environment.MEDIA_MOUNTED)) {
            for (File externalCacheDir : ContextCompat.getExternalCacheDirs(context)) {
                if (externalCacheDir.listFiles() != null) {
                    for (File file : externalCacheDir.listFiles()) {
                        if (file.getName().equals(VIDEO_CACHE_DIR) && file.isDirectory()) {
                            for (File listFile : file.listFiles()) {
                                listFile.delete();
                            }
                            break;
                        }
                    }
                }
            }
        } else {
            File mDataDir = null;
            mDataDir = context.getCacheDir();
            if (mDataDir.exists() && mDataDir.listFiles() != null)
                for (File file : mDataDir.listFiles()) {
                    if (file.getName().equals(VIDEO_CACHE_DIR) && file.isDirectory()) {
                        for (File listFile : file.listFiles()) {
                            listFile.delete();
                        }
                        break;
                    }
                }
        }
    }

    public boolean checkIfFileExists(String from, String imageName) {
        File file = getImage(from, imageName);
        return file != null && file.exists();
    }


    public boolean checkIfAudioExists(String from, String imageName) {
        File file = getAudioFile(from, imageName);
        return file != null && file.exists();
    }


    public File getFile(String from, String fileName) {
        File file = null;
        try {
            String root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC).toString();
            File myDir = new File(root);
            if (!myDir.exists())
                return null;

            String path = "";
            switch (from) {
                case Constants.TAG_SENT:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                    break;
                case "profile":
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                    break;
                case Constants.TAG_THUMBNAIL:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                    break;
                case Constants.TAG_AUDIO_SENT:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                    break;
                case Constants.TAG_AUDIO_RECEIVE:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                    break;
                default:
                    path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                    break;
            }
            file = new File(myDir.getPath() + path + fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return file;
    }

    public byte[] getFileBytes(String filePath) {
        File file = new File(filePath);
        int size = (int) file.length();
        byte[] bytes = new byte[size];
        try {
            BufferedInputStream buf = new BufferedInputStream(new FileInputStream(file));
            buf.read(bytes, 0, bytes.length);
            buf.close();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return bytes;
    }

    public boolean ifFolderExists(String from) {
        String path = "";
        switch (from) {
            case Constants.TAG_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                break;
            case "profile":
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                break;
            case Constants.TAG_THUMBNAIL:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                break;
            case Constants.TAG_AUDIO_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                break;
            case Constants.TAG_AUDIO_RECEIVE:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                break;
            default:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                break;
        }

        File sdcard = Environment.getExternalStorageDirectory();
        File folder = new File(sdcard.getAbsoluteFile(), path);
        if (!folder.exists()) {
            folder.mkdirs();
            return true;
        }
        return true;
    }

    public boolean ifAudioFolderExists(String from) {
        String path = "";
        switch (from) {
            case Constants.TAG_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                break;
            case "profile":
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                break;
            case Constants.TAG_THUMBNAIL:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                break;
            case Constants.TAG_AUDIO_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                break;
            case Constants.TAG_AUDIO_RECEIVE:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                break;
            default:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                break;
        }

        File sdcard = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC);
        File folder = new File(sdcard.getAbsoluteFile(), path);
        if (!folder.exists()) {
            folder.mkdirs();
            return true;
        }
        return true;
    }

    //addons voiceRecord
    public File createDirectory(String from, String fileName) {
        File folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC) + getPath(from));
        if (!folder.exists()) {
            folder.mkdirs();
        }


        File noMediaFile = new File(folder.getAbsoluteFile(), fileName);
        try {
            if (!noMediaFile.exists()) {
                noMediaFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return folder;
    }

    public String getPathMusic(String from) {
        File sdcard = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            sdcard = getRootDir(context);
        } else {
            sdcard = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC);
        }
        if (!sdcard.exists()) {
            sdcard.mkdir();
        }
        File folder = new File(sdcard.getAbsoluteFile(), getPath(from));
        if (!folder.exists()) {
            folder.mkdirs();
        }
        Log.d(TAG, "getPath: " + (folder.exists()));
      /*  File noMediaFile = new File(folder.getAbsoluteFile(), ".nomedia");
        Log.d(TAG, "getPath: "+noMediaFile.getAbsolutePath());

        try {
            if (!noMediaFile.exists()) {
                noMediaFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }*/
        Log.d(TAG, "getPath: " + folder.getPath());
        return folder.getPath();
    }

    public String getPath(String from) {
        String path = "";
        switch (from) {
            case Constants.TAG_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Sent/";
                break;
            case "profile":
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/Profile/";
                break;
            case Constants.TAG_THUMBNAIL:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/.thumbnails/";
                break;
            case Constants.TAG_AUDIO_SENT:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/Sent/";
                break;
            case Constants.TAG_AUDIO_RECEIVE:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name).replaceAll(" ", "") + "_Audio/";
                break;
            default:
                path = "/" + context.getString(R.string.app_name) + "/" + context.getString(R.string.app_name) + "Images/";
                break;
        }


        return path;
    }

    public int getMediaDuration(Context context, Uri fileUri) {
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        mmr.setDataSource(context, fileUri);
        String durationStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
        try {
            int duration = Integer.parseInt(durationStr);
            Log.d(TAG, "getMediaDuration: " + duration);
            return duration;
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public long getMediaDuration(Context context, Uri fileUri, String fileType) {
        long duration = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (fileType.equals(Constants.TAG_AUDIO)) {
                String[] projection = new String[]{
                        MediaStore.Audio.Media._ID,
                        MediaStore.Audio.Media.DISPLAY_NAME,
                        MediaStore.MediaColumns.DURATION
                };
                Cursor cursor = context.getContentResolver().query(fileUri, projection, null, null, null);

                if (cursor != null && cursor.moveToFirst()) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DURATION);
                    duration = cursor.getLong(columnIndex);
                }
                if (cursor != null) {
                    cursor.close();
                }
            } else {
                String[] projection = new String[]{
                        MediaStore.Video.Media._ID,
                        MediaStore.Video.Media.DISPLAY_NAME,
                        MediaStore.Video.Media.DURATION,
                        MediaStore.Video.Media.SIZE
                };
                Cursor cursor = context.getContentResolver().query(fileUri, projection, null, null, null);
                if (cursor != null && cursor.getCount() != 0) {
                    int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
                    cursor.moveToFirst();
                    duration = cursor.getLong(columnIndex);
                }
                if (cursor != null) {
                    cursor.close();
                }
            }
        } else {
            duration = getMediaDuration(context, fileUri);
        }
        return duration;
    }

    public int getMediaDuration(File srcFile) {
        Log.d(TAG, "getMediaDuration: " + (srcFile.length()));
        if (srcFile != null && srcFile.length() > 0) {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            mmr.setDataSource(srcFile.getAbsolutePath());
            String durationStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            try {
                return Integer.parseInt(durationStr);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    public Uri getUriFromFile(File file) {
        return FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", file);
    }

    public Uri getUriFromId(long fileId, String from) {
        Uri returnUri = null;
        Uri collection;
        switch (from) {
            case Constants.TAG_IMAGE:
                collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                break;
            case Constants.TAG_AUDIO_RECEIVE:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL);
                } else {
                    collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }
                break;
            case Constants.TAG_VIDEO:
                collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                break;
            default:
                collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL);
                break;
        }
        returnUri = ContentUris.withAppendedId(collection, fileId);
        if (returnUri != null) {
            Log.d(TAG, "getUriFromId: " + returnUri.getPath());
        }
        return returnUri;
    }

}
