package com.app.pagetime.helper;

import android.app.DownloadManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import com.app.pagetime.R;
import com.app.pagetime.utils.Constants;

/**
 * Created by hitasoft on 30/6/18.
 */

public abstract class DownloadFiles extends AsyncTask<String, Integer, String> {
    private static final String TAG = "DownloadFiles";
    private final Context mContext;
    private final StorageUtils storageManager;

    public DownloadFiles(Context context) {
        this.mContext = context;
        storageManager = StorageUtils.getInstance(context);
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        super.onProgressUpdate(values);
        Log.d(TAG, "onProgressUpdate: " + values[0]);
    }

    @Override
    protected String doInBackground(String... strings) {
        String from = strings[1];
        String fileName = getFileName(strings[0]);
        if (!fileName.toLowerCase().endsWith(".mp3")) {
            fileName = fileName + ".mp3";
        }
        boolean downloading = true;
        boolean downloaded = false;
        Log.d(TAG, "doInBackground: "+Build.VERSION.SDK_INT );
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            DownloadManager downloadmanager = (DownloadManager) mContext.getSystemService(Context.DOWNLOAD_SERVICE);
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(strings[0]));
            request.setTitle(fileName);
            request.setDescription(mContext.getString(R.string.download));
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN);
            long fileId;
            switch (from) {
                case Constants.TAG_AUDIO_RECEIVE: {
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, storageManager.getPath(from) + fileName);
                    break;
                }
                case Constants.TAG_VIDEO: {
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES, storageManager.getPath(from) + fileName);
                    break;
                }
                case Constants.TAG_DOCUMENT:
                default: {
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOCUMENTS, storageManager.getPath(from) + fileName);
                }
                break;
            }
            fileId = downloadmanager.enqueue(request);
            DownloadManager.Query query = null;
            query = new DownloadManager.Query();
            Log.d(TAG, "doInBackground: " + fileId);

            Cursor c = null;
            if (query != null) {
                query.setFilterByStatus(DownloadManager.STATUS_FAILED | DownloadManager.STATUS_PAUSED | DownloadManager.STATUS_SUCCESSFUL | DownloadManager.STATUS_RUNNING | DownloadManager.STATUS_PENDING);
            } else {
                downloaded = true;
                Uri downloadedUri = downloadmanager.getUriForDownloadedFile(fileId);
                return downloadedUri.getPath();
            }

            while (downloading) {
                c = downloadmanager.query(query);
                if (c.moveToFirst()) {
                    int status = c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        downloading = false;
                        downloaded = true;
                        break;
                    }
                    if (status == DownloadManager.STATUS_FAILED) {
                        Log.e(TAG, "STATUS_FAILED");
                        downloading = false;
                        break;
                    }
                }
            }
            if (downloaded) {
                Uri downloadedUri = downloadmanager.getUriForDownloadedFile(fileId);
                Log.d(TAG, "doInBackground: " + downloadedUri);
                return downloadedUri.getPath();
            } else return null;
        }
        return null;
    }

    private void doProgress(int progress) {
        publishProgress(progress);
    }

    private String getFileName(String url) {
        String imgSplit = url;
        int endIndex = imgSplit.lastIndexOf("/");
        if (endIndex != -1) {
            imgSplit = imgSplit.substring(endIndex + 1);
        }
        return imgSplit;
    }

    protected abstract void onPostExecute(String downPath);
}
