package com.cashgate.chobi.Zego;
import android.util.Log;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class HmacVerifier {
    private static final String TAG = "HmacVerifier";

    public static boolean verifyHmacSHA256(String secretKey, String data, String expectedHmac) {
        try {
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
            sha256_HMAC.init(secretKeySpec);

            byte[] hmacBytes = sha256_HMAC.doFinal(data.getBytes());
            String computedHmac = bytesToHex(hmacBytes);

            return computedHmac.equals(expectedHmac);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte aByte : bytes) {
            result.append(Integer.toString((aByte & 0xff) + 0x100, 16).substring(1));
        }
        return result.toString();
    }

    // Example usage:
    public static void main(String[] args) {
        String secretKey = "your_secret_key";
        String data = "Hello, world!";
        String expectedHmac = "place_expected_hmac_here";

        boolean isVerified = verifyHmacSHA256(secretKey, data, expectedHmac);
        if (isVerified) {
            Log.e(TAG, "pusher HMAC verification successful! Data integrity verified." );
            System.out.println("HMAC verification successful! Data integrity verified.");
        } else {
            Log.e(TAG, "pusher HMAC verification failed! Data might have been tampered. " );
            System.out.println("HMAC verification failed! Data might have been tampered.");
        }
    }
}