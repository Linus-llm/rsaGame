package app;
import java.math.BigInteger;

public class SimpleRsa {

    static final long MAX_SAFE_MODULUS = 3_037_000_499L;

    private long n;
    private long e;
    private long d;

    public long gcd(long e, long phi){
        // phi = (p-1)*(q*-1)
        // keep using modulus until 0 if the second last rest equals 1 then correct
        while(phi!=0){
            long rest = e % phi;

            //replace e with phi
            e = phi;
            //replace phi with rest
            phi = rest;
        }
        return e;
    }

    public void generateKeys(long p, long q, long e){
        //check that p and q are prime numbers
        if (p < 2 || q < 2 || p == q || !(BigInteger.valueOf(p).isProbablePrime(40)) ||
                !(BigInteger.valueOf(q).isProbablePrime(40))) { //if true => not prime

            throw new IllegalArgumentException("p and q should be 2 different prime numbers");
        }
        //calculate n
        long n = Math.multiplyExact(p, q);
        //calculate phi
        long phi = Math.multiplyExact((p-1),(q-1));

        if (n>MAX_SAFE_MODULUS){
            throw new IllegalArgumentException("n=p*q er for stor til at bruge");
        }

        // e skal opfylde 1 < e < φ(n) og gcd(e, φ(n)) = 1.
        if (e <= 1 || e >= phi || gcd(e, phi) != 1) {
            throw new IllegalArgumentException("Invalid e");
        }

        //calculate d with e and phi
        long d = modInverse(e, phi);
        this.d = d;
        this.e = e;
        this.n = n;


    }

    // Provided
    public long modInverse(long a, long modulus) {
        return java.math.BigInteger.valueOf(a)
                .modInverse(java.math.BigInteger.valueOf(modulus))
                .longValueExact();
    }


    public long modPow(long base, long exponent, long modulus) {
        if (exponent <0){
            throw new IllegalArgumentException("exponent skal være positiv");
        }

        if (modulus<1 || modulus>MAX_SAFE_MODULUS){
            throw new IllegalArgumentException("modulud skal være mellem 1 og "+ MAX_SAFE_MODULUS);
        }

        if (base<0){
            throw new IllegalArgumentException("base skal være positiv");
        }

        long result = 1% modulus;
        base = base % modulus;

        while (exponent>0){
            if (exponent %2==1){
                result=(result*base)%modulus;
            }

            base =(base*base)%modulus;

            exponent =exponent/2;
        }

        return result;
    }

}
