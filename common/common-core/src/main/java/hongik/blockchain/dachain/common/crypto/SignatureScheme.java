package hongik.blockchain.dachain.common.crypto;

// 전자서명 알고리즘
public interface SignatureScheme {

    // 키 쌍 생성
    Signer generateSigner();

    boolean verify(byte[] publicKey, byte[] message, byte[] signature);
}
