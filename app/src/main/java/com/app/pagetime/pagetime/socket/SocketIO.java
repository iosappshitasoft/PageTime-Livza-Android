package com.app.pagetime.pagetime.socket;

import android.content.Context;

import com.github.nkzawa.socketio.client.IO;
import com.github.nkzawa.socketio.client.Socket;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.Constants;

import java.net.URISyntaxException;

public class SocketIO {
    private static final String TAG = SocketIO.class.getSimpleName();
    private static Socket mSocket;
    private Context mContext;
    private SocketEvents events;

    public SocketIO(Context mContext) {
        this.mContext = mContext;
        if (mSocket == null) {
            try {
                IO.Options options = new IO.Options();
                options.reconnection = true;
                options.forceNew = false;
                mSocket = IO.socket(Constants.SOCKET_IO_URL, options);
            } catch (URISyntaxException e) {
                Logging.e(TAG, "SocketIO: " + e.getMessage());
                mSocket = null;
            }
        }
    }

    public Socket getInstance() {
        return mSocket;
    }

    public void setSocketEvents(SocketEvents events) {
        this.events = events;
    }

    public interface SocketEvents {

    }

}
