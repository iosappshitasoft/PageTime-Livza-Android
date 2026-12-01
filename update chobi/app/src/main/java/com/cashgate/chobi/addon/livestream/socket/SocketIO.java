package com.cashgate.chobi.addon.livestream.socket;

import android.content.Context;

import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.Logging;
import com.github.nkzawa.socketio.client.IO;
import com.github.nkzawa.socketio.client.Socket;

import java.net.URISyntaxException;

public class SocketIO {
    private static final String TAG = SocketIO.class.getSimpleName();
    private static Socket mSocket;
    private Context mContext;
    private SocketEvents events;
    private SocketIO socketIO;

    public SocketIO(Context mContext) {
        this.mContext = mContext;
        if (mSocket == null) {
            try {
                mSocket = IO.socket(Constants.SOCKET_IO_URL);
            } catch (URISyntaxException e) {
                Logging.e(TAG, "SocketIO: "+e.getMessage());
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
