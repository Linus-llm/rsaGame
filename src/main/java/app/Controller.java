package app;

import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

public class Controller {
    ServiceClass sc = new ServiceClass();
    SimpleRsa rsa = new SimpleRsa();
    public Controller() {
    }
    public record PrimeNumbers(long p, long q) {}
    public record PhiNE(long phi, long n, long e) {}
    public record D(long d){}
    public record PlayerDecryptedMsg(String x){}
    public record Cipher(long[] cipher){}
    private long p;
    private long q;
    private long n;
    private long e;
    private long phi;
    private long d;
    private String messageToBeEncrypted = "EscapeRoom";


    public void handleStart(@NotNull Context context) {
        PrimeNumbers primes = context.bodyAsClass(PrimeNumbers.class);
        if(!sc.handleValidationOfPandQ(primes.q(), primes.p())){
            context.json("p and q are either the same or not primes");
            return;
        }
        if (!sc.isModulusWithinLimit(primes.p(), primes.q())) {
            context.json("Produktet p × q er for stort. Vælg mindre primtal.");
            return;
        }
        this.p = primes.p();
        this.q = primes.q();
        context.json(true);
    }

    public void handleGeneratePublicKey(Context context){
        //Level 2: Generate the Public Key
        //Spilleren skal nu anvende de valgte primtal til at bestemme:
        //
        //n = p × q
        //φ(n) = (p − 1) × (q − 1)
        //En gyldig værdi for e.
        //Programmet skal kontrollere, at e opfylder kravene til RSA. Spilleren skal herefter kunne generere sin public key.

        //bruger beregner n
        //bruger beregner phi
        //bruger giver e og jeg tjekker
        PhiNE phine = context.bodyAsClass(PhiNE.class);

        if (!sc.handleValidationOfN(phine.n(), p, q)) {
            context.json("n er forkert. Brug p × q.");
            return;
        }

        if (!sc.validationOfPhi(phine.phi(), p, q)) {
            context.json("φ(n) er forkert. Brug (p - 1) × (q - 1).");
            return;
        }

        if(!sc.validationOfE(phine.e(), phine.phi())){
            context.json("e er forkert, prøv andet");
            return;
        }
        rsa.generateKeys(p, q, phine.e());
        this.n = phine.n();
        this.phi = phine.phi();
        this.e = phine.e();
        context.json("Public key: (" + n + ", " + e + ")");
    }

    public void handleGeneratePrivateKey(Context context){
        //brugeren skal udregne værdien for d
        //vi skal tjekke (e × d) mod φ(n) = 1
        D dRecord = context.bodyAsClass(D.class);
        if(!sc.validationOfD(phi, e, dRecord.d())){
            context.json("Gang dit d med e, og dividér med φ(n). Resten skal være 1.");
            return;
        }
        this.d = dRecord.d();
        context.json("private key: (" + n + ", " + d + ")");
    }

    public void handlePlayerGetsEncryptedMsg(Context context) {
        if (n == 0) {
            context.json("Generér først din offentlige nøgle i niveau 2.");
            return;
        }
        if (n <= messageToBeEncrypted.codePoints().max().orElse(0)) {
            context.json("n er for lille til at kryptere beskeden. Start forfra med større primtal.");
            return;
        }

        context.json(sc.encryptText(messageToBeEncrypted, e, n));
    }

    public void handleDecryptMessage(Context context) {
        Cipher cipher = context.bodyAsClass(Cipher.class);
        String message = sc.decryptText(cipher, d, n);
        context.json(message);
    }

    public void handleVictory(Context context){
        PlayerDecryptedMsg playerDecryptedMsg = context.bodyAsClass(PlayerDecryptedMsg.class);
        if(messageToBeEncrypted.equals(playerDecryptedMsg.x())){
            context.json("Du har gennemført spillet og har succesfuldt dekrypteret adgangskoden");
            return;
        }
        context.json("Det var ikke rigtigt prøv igen");
    }


}
