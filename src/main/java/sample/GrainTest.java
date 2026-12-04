package sample;

public class GrainTest {

    // 测试算法标识：Grain / Grain-128 / Grain-128AEAD
    private static final String ALGORITHM_GRAIN = "Grain";
    private static final String ALGORITHM_GRAIN_128 = "Grain-128";
    private static final String ALGORITHM_GRAIN_128_AEAD = "Grain-128AEAD";

    public byte[] encryptGrain(byte[] plaintext, byte[] key, byte[] iv) {
        // 占位测试逻辑，用于验证静态/密码资产扫描器是否能识别 Grain 标识
        return plaintext;
    }

    public byte[] decryptGrain128(byte[] ciphertext, byte[] key, byte[] iv) {
        return ciphertext;
    }

    public static void main(String[] args) {
        GrainTest test = new GrainTest();
        byte[] data = "hello".getBytes();
        byte[] key = new byte[16];
        byte[] iv = new byte[12];
        test.encryptGrain(data, key, iv);
        test.decryptGrain128(data, key, iv);
        System.out.println(ALGORITHM_GRAIN + " / " + ALGORITHM_GRAIN_128 + " / " + ALGORITHM_GRAIN_128_AEAD);
    }
}
