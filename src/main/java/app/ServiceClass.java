package app;

import java.math.BigInteger;
import java.util.List;

public class ServiceClass {
    static final long MAX_SAFE_MODULUS = 3_037_000_499L;
    SimpleRsa rsa = new SimpleRsa();

    public boolean handleValidationOfPandQ(long q, long p){
        if (p < 2 || q < 2 || p == q || !(BigInteger.valueOf(p).isProbablePrime(40)) ||
                !(BigInteger.valueOf(q).isProbablePrime(40))) { //if true => not prime

            return false;
        }
        return true;
    }

    public boolean isModulusWithinLimit(long p, long q) {
        return p >= 2 && q >= 2 && p <= MAX_SAFE_MODULUS / q;
    }

    public boolean handleValidationOfN(long n, long p, long q) {
        return n == p * q;
    }

    public boolean validationOfPhi(long phi, long p, long q) {
        return phi == Math.multiplyExact(p - 1, q - 1);
    }

    public boolean validationOfE(long e, long phi){
        if (e <= 1 || e >= phi || rsa.gcd(e, phi) != 1) {
            return false;
        }
        return true;
    }

    public boolean validationOfD(long phi, long e, long d){
        if(Math.multiplyExact(e,d)%phi != 1){
            return false;
        }
        return true;
    }

    public long[] encryptText(String message, long e, long n) {


        int[] codePoints = message.codePoints().toArray();

        long[] encrypted = new long[codePoints.length];

        for (int i = 0; i < codePoints.length; i++){
            encrypted[i] = encrypt(codePoints[i], e, n);
        }
        return encrypted;
    }

    public String decryptText(Controller.Cipher encrypted, long d, long n) {

        StringBuilder message = new StringBuilder();

        for(long l : encrypted.cipher()) {
            l = decrypt(l, d, n);
            message.appendCodePoint((int)l);
        }


        return message.toString();
    }

    public long encrypt(long message, long e, long n) {
        if(validateInput(message, n)){
            return rsa.modPow(message, e, n);
        }
        return 0;

    }
    public long decrypt(long cipher, long d, long n) {

        validateInput(cipher, n);

        return rsa.modPow(cipher, d, n);

    }

    private boolean validateInput(long value, long n) {
        if (value < 0 || value >= n) {
            return false;
        }
        return true;
    }

}
