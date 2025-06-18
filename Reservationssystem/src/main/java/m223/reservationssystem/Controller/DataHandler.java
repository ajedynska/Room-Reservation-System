package m223.reservationssystem.Controller;

import m223.reservationssystem.Exception.NotSupportedInput;
import m223.reservationssystem.Model.Reservation;
import m223.reservationssystem.Model.ReservationPlain;
import m223.reservationssystem.Model.ReservationRoomTime;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;

public class DataHandler {
    public static final DateTimeFormatter patternDate = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter patternTime = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final int MaxLetters = 122; //128 without padding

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
            Cipher cipher = Cipher.getInstance("RSA/ECB/NoPadding"); //RSA/ECB/NoPadding - RSA/ECB/PKCS1Padding
            cipher.init(Cipher.ENCRYPT_MODE, privateKey);
            return cipher.doFinal(data);

        }catch(IllegalBlockSizeException | NoSuchAlgorithmException | NoSuchPaddingException |
               BadPaddingException ignored){
            return null;
        }
    }

    public static byte[] decrypt(PublicKey publicKey, byte[] data) throws InvalidKeyException {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, publicKey);
            byte[] decrypted = cipher.doFinal(data);
            return removeEmptyBytes(decrypted);
        }catch(NoSuchAlgorithmException ignored) {
            return null;
        }catch (NoSuchPaddingException |BadPaddingException | IllegalBlockSizeException e) {
            throw new InvalidKeyException();
        }
    }

    private static byte[] removeEmptyBytes(byte[] input) {
        for (int i = 0; i < 224; i++) { //224 = 256 - 32
            if (input[i] != 0) {
                return input;
            }
        }

        byte[] result = new byte[32];
        System.arraycopy(input, 224, result, 0, 32);
        return result;
    }

    public static byte[] getBytesFromString(String string) {
        return string.getBytes(StandardCharsets.UTF_8);
    }

    public static byte[] getBytesFromStringWithChecking(String string) throws NotSupportedInput {
        if(string == null || string.length() > MaxLetters ||
                !string.codePoints().allMatch(cp -> cp >= 0x0 && cp <= 0x7FF)){
            throw new NotSupportedInput();
        }

        return string.getBytes(StandardCharsets.UTF_8);
    }

    public static String getStringFromBytes(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static String getBase64FromKey(Key key) {
        byte[] keyBytes = key.getEncoded();
        return Base64.getEncoder().encodeToString(keyBytes);
    }

    public static PrivateKey getPrivateKeyFromBase64(String base64Key) throws InvalidKeyException {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = null;
        try{
            keyFactory = KeyFactory.getInstance("RSA");
        }catch(NoSuchAlgorithmException ignored){}
        try{
            return keyFactory.generatePrivate(keySpec);
        }catch(InvalidKeySpecException e){throw new InvalidKeyException();}

    }

    public static PublicKey getPublicKeyFromBase64(String base64Key) throws InvalidKeyException {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = null;
        try{
            keyFactory = KeyFactory.getInstance("RSA");
        }catch(NoSuchAlgorithmException ignored){}
        try{
            return keyFactory.generatePublic(keySpec);
        }catch(InvalidKeySpecException e){throw new InvalidKeyException();}
    }

    public static boolean checkPublicKey(PublicKey publicKey, ReservationPlain reservationPlain, byte[] hashBefore) {
        byte[] hashBeforeDecrypted;
        byte[] hashCalc;
        try{
            hashBeforeDecrypted = DataHandler.decrypt(publicKey, hashBefore);
            hashCalc = DataHandler.generateHash(reservationPlain.getRoomNumber(), reservationPlain.getReservationRoomTime(), reservationPlain.getNote(), reservationPlain.getParticipantList());
        }catch(InvalidKeyException e){
            return false;
        }
        return Arrays.equals(hashBeforeDecrypted, hashCalc);
    }

    public static boolean checkPublicKey(PublicKey publicKey, Reservation reservation) {
        byte[] hashBeforeDecrypted;
        byte[] hashCalc;
        try{
            hashBeforeDecrypted = DataHandler.decrypt(publicKey, reservation.getHash());
            ReservationPlain reservationPlain = reservation.getReservationPlain(publicKey);
            hashCalc = DataHandler.generateHash(reservationPlain.getRoomNumber(), reservationPlain.getReservationRoomTime(), reservationPlain.getNote(), reservationPlain.getParticipantList());
        }catch(InvalidKeyException e){
            return false;
        }
        return hashBeforeDecrypted.equals(hashCalc); //returns false because hashBeforeDecrypted Array has his byte values in the last places of the array
    }

    public static boolean checkPrivateKey(PrivateKey privateKey, Reservation reservation) {

        PublicKey publicKey;
        try{
            publicKey = calculatePublicKey(privateKey);
        }catch(InvalidKeyException e){return false;}

        return checkPublicKey(publicKey, reservation);

    }

    public static PublicKey calculatePublicKey(PrivateKey privateKey) throws InvalidKeyException {
        RSAPrivateCrtKey privateCrtKey = (RSAPrivateCrtKey) privateKey;
        RSAPublicKeySpec pubSpec = new RSAPublicKeySpec(privateCrtKey.getModulus(), privateCrtKey.getPublicExponent());
        try{
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(pubSpec);
            return publicKey;
        } catch (NoSuchAlgorithmException ignored) {
        }catch(InvalidKeySpecException e){throw new InvalidKeyException();}

        return null;
    }
}
