package m223.reservationssystem.Controller;

import m223.reservationssystem.Model.ReservationRoomTime;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class DataHandler {
    public static final DateTimeFormatter patternDate = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter patternTime = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static byte[] generateHash(String roomNumber, ReservationRoomTime reservationRoomTime, String note, String participantList) {
        byte[] allByteArray = new byte[getBytesFromString(roomNumber).length + reservationRoomTime.getBytes().length + getBytesFromString(note).length + getBytesFromString(participantList).length];

        ByteBuffer buff = ByteBuffer.wrap(allByteArray);
        buff.put(getBytesFromString(roomNumber));
        buff.put(reservationRoomTime.getBytes());
        buff.put(getBytesFromString(note));
        buff.put(getBytesFromString(participantList));

        byte[] combined = buff.array();

        MessageDigest digest;
        try{
            digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(combined);
        }catch(NoSuchAlgorithmException e){
            e.printStackTrace();
            return null;
        }
    }

    public static KeyPair generateKeyPair() {
        try{
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            return keyGen.generateKeyPair();
        } catch (NoSuchAlgorithmException ignored) {
            return null;
        }

    }

    public static byte[] encrypt(PrivateKey privateKey, byte[] data) throws InvalidKeyException {
        try{
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, privateKey);
            return cipher.doFinal(data);

        }catch(IllegalBlockSizeException | NoSuchAlgorithmException | NoSuchPaddingException |
               BadPaddingException ignored){
            return null;
        }
    }

    public static byte[] decrypt(PublicKey publicKey, byte[] data) throws InvalidKeyException {
        try{
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, publicKey);
            return cipher.doFinal(data);

        }catch(IllegalBlockSizeException | NoSuchAlgorithmException | NoSuchPaddingException |
               BadPaddingException ignored){
            return null;
        }
    }

    public static byte[] getBytesFromString(String string) {
        return string.getBytes(StandardCharsets.UTF_8);
    }

    public static String getStringFromBytes(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static String getBase64FromPrivateKey(PrivateKey privateKey) {
        byte[] keyBytes = privateKey.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static String getBase64FromPublicKey(PublicKey publicKey) {
        byte[] keyBytes = publicKey.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static PrivateKey getPrivateKeyFromBase64(String base64Key) throws InvalidKeySpecException {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = null;
        try{
            keyFactory = KeyFactory.getInstance("RSA");
        }catch(NoSuchAlgorithmException ignored){}
        return keyFactory.generatePrivate(keySpec);
    }

    public static PublicKey getPublicKeyFromBase64(String base64Key) throws InvalidKeySpecException {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = null;
        try{
            keyFactory = KeyFactory.getInstance("RSA");
        }catch(NoSuchAlgorithmException ignored){}
        return keyFactory.generatePublic(keySpec);
    }
}
