package com.app.pagetime.zego;

import android.util.Base64;

import com.app.pagetime.utils.Constants;

import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Client-side ZEGOCLOUD Token04 generator (Server Secret).
 */
public final class ZegoTokenHelper {

    private static final String VERSION_FLAG = "04";
    private static final int IV_LENGTH = 16;
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int DEFAULT_TTL_SECONDS = 24 * 60 * 60;

    private ZegoTokenHelper() {
    }

    public static String generateToken(String userId) {
        return generateToken(userId, DEFAULT_TTL_SECONDS);
    }

    public static String generateToken(String userId, int ttlSeconds) {
        if (userId == null || userId.length() == 0 || userId.length() > 64) {
            throw new IllegalArgumentException("illegal userId");
        }
        String secret = Constants.ZEGOCLOUD_SERVER_SECRET;
        if (secret == null || secret.length() != 32) {
            throw new IllegalArgumentException("illegal server secret");
        }

        byte[] ivBytes = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(ivBytes);

        try {
            JSONObject json = new JSONObject();
            long nowTime = System.currentTimeMillis() / 1000;
            long expireTime = nowTime + ttlSeconds;
            json.put("app_id", Constants.ZEGOCLOUD_APP_ID);
            json.put("user_id", userId);
            json.put("ctime", nowTime);
            json.put("expire", expireTime);
            json.put("nonce", new Random().nextInt());
            json.put("payload", "");

            byte[] contentBytes = encrypt(json.toString().getBytes(StandardCharsets.UTF_8),
                    secret.getBytes(StandardCharsets.UTF_8), ivBytes);

            ByteBuffer buffer = ByteBuffer.wrap(new byte[contentBytes.length + IV_LENGTH + 12]);
            buffer.order(ByteOrder.BIG_ENDIAN);
            buffer.putLong(expireTime);
            packBytes(ivBytes, buffer);
            packBytes(contentBytes, buffer);

            return VERSION_FLAG + Base64.encodeToString(buffer.array(), Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("failed to generate zego token", e);
        }
    }

    private static byte[] encrypt(byte[] content, byte[] secretKey, byte[] ivBytes) throws Exception {
        SecretKeySpec key = new SecretKeySpec(secretKey, "AES");
        IvParameterSpec iv = new IvParameterSpec(ivBytes);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        return cipher.doFinal(content);
    }

    private static void packBytes(byte[] buffer, ByteBuffer target) {
        target.putShort((short) buffer.length);
        target.put(buffer);
    }
}
