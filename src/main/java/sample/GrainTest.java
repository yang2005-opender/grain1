package sample;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class GrainTest {

    public static final String ALG_GRAIN_V1 = "Grain-v1";
    public static final String ALG_GRAIN_128 = "Grain-128";
    public static final String ALG_GRAIN_128_AEAD = "Grain-128AEAD";

    private final String cipherName;
    private final byte[] key;
    private final byte[] iv;
    private int[] lfsr;
    private int[] nfsr;

    public GrainTest(String cipherName, byte[] key, byte[] iv) {
        this.cipherName = cipherName;
        this.key = Arrays.copyOf(key, key.length);
        this.iv = Arrays.copyOf(iv, iv.length);
        initRegisters();
    }

    private void initRegisters() {
        this.lfsr = new int[128];
        this.nfsr = new int[128];
        for (int i = 0; i < 128; i++) {
            int keyBit = (key[i % key.length] >>> (i % 8)) & 1;
            int ivBit = (iv[i % iv.length] >>> (i % 8)) & 1;
            this.lfsr[i] = keyBit ^ ivBit ^ (i & 1);
            this.nfsr[i] = keyBit ^ ((i >>> 1) & 1);
        }
        for (int round = 0; round < 32; round++) {
            nextKeystreamBit();
        }
    }

    private int nextKeystreamBit() {
        int lOut = lfsr[0] ^ lfsr[7] ^ lfsr[38] ^ lfsr[70] ^ lfsr[81] ^ lfsr[96];
        int nOut = nfsr[0] ^ nfsr[12] ^ nfsr[95] ^ (nfsr[9] & nfsr[37]);
        int filterOut = lfsr[12] ^ lfsr[95] ^ (nfsr[12] & lfsr[95]);

        for (int i = 0; i < 127; i++) {
            lfsr[i] = lfsr[i + 1];
            nfsr[i] = nfsr[i + 1];
        }
        lfsr[127] = lOut;
        nfsr[127] = nOut ^ lfsr[0];

        return filterOut ^ lOut;
    }

    private byte nextKeystreamByte() {
        int b = 0;
        for (int i = 0; i < 8; i++) {
            b = (b << 1) | nextKeystreamBit();
        }
        return (byte) (b & 0xFF);
    }

    public byte[] processStream(byte[] input) {
        byte[] output = new byte[input.length];
        for (int i = 0; i < input.length; i++) {
            output[i] = (byte) (input[i] ^ nextKeystreamByte());
        }
        return output;
    }

    public static void main(String[] args) {
        byte[] key = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        byte[] iv = "abcdef012345".getBytes(StandardCharsets.UTF_8);
        byte[] plain = "Grain stream cipher test payload".getBytes(StandardCharsets.UTF_8);

        for (String alg : new String[]{ALG_GRAIN_V1, ALG_GRAIN_128, ALG_GRAIN_128_AEAD}) {
            GrainTest cipher = new GrainTest(alg, key, iv);
            byte[] ct = cipher.processStream(plain);
            GrainTest decipher = new GrainTest(alg, key, iv);
            byte[] pt = decipher.processStream(ct);
            System.out.println(alg + " -> " + new String(pt, StandardCharsets.UTF_8));
        }
    }
}
