import app.Controller.Cipher;
import app.ServiceClass;
import app.SimpleRsa;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ServiceClassTest {
    private static final long P = 61;
    private static final long Q = 53;
    private static final long N = 3233;
    private static final long PHI = 3120;
    private static final long E = 17;
    private static final long D = 2753;

    private final ServiceClass service = new ServiceClass();
    private final SimpleRsa rsa = new SimpleRsa();

    @Test
    public void arePandQPrimes() {
        assertTrue(service.handleValidationOfPandQ(Q, P));
        assertFalse(service.handleValidationOfPandQ(P, P));
        assertFalse(service.handleValidationOfPandQ(Q, 21));
        assertFalse(service.handleValidationOfPandQ(1, P));
    }

    @Test
    public void arePandQTooBig() {
        assertTrue(service.isModulusWithinLimit(P, Q));
        assertTrue(service.isModulusWithinLimit(13, 233_615_423));
        assertFalse(service.isModulusWithinLimit(13, 233_615_424));
        assertFalse(service.isModulusWithinLimit(Long.MAX_VALUE, 2));
    }

    @Test
    public void isProductOfPrimesEqualToN() {
        assertTrue(service.handleValidationOfN(N, P, Q));
        assertFalse(service.handleValidationOfN(N + 1, P, Q));
    }

    @Test
    public void isPhiCorrect() {
        assertTrue(service.validationOfPhi(PHI, P, Q));
        assertFalse(service.validationOfPhi(N, P, Q));
    }

    @Test
    public void isPublicExponentValid() {
        assertTrue(service.validationOfE(E, PHI));
        assertFalse(service.validationOfE(15, PHI));
        assertFalse(service.validationOfE(1, PHI));
        assertFalse(service.validationOfE(PHI, PHI));
    }

    @Test
    public void isDvalid() {
        assertTrue(service.validationOfD(PHI, E, D));
        assertFalse(service.validationOfD(PHI, E, D + 1));
    }

    @Test
    public void encryptionOfText() {
        assertArrayEquals(new long[] {1859, 2680, 2790}, service.encryptText("RSA", E, N));
    }

    @Test
    public void decryptionOfText() {
        Cipher ciphertext = new Cipher(new long[] {1859, 2680, 2790});
        assertEquals("RSA", service.decryptText(ciphertext, D, N));
    }

    @Test
    public void gcdReturnValid() {
        assertEquals(1L, rsa.gcd(E, PHI));
        assertEquals(15L, rsa.gcd(15, PHI));
        assertEquals(PHI, rsa.gcd(PHI, 0));
    }

    @Test
    public void modPow() {
        assertEquals(445L, rsa.modPow(4, 13, 497));
        assertEquals(1L, rsa.modPow(4, 0, 497));
        assertEquals(49L, rsa.modPow(504, 2, 497));
    }
}
