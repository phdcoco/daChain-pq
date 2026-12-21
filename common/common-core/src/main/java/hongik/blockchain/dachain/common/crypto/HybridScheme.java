package hongik.blockchain.dachain.common.crypto;

import hongik.blockchain.dachain.common.codec.ByteReader;
import hongik.blockchain.dachain.common.codec.ByteWriter;
import hongik.blockchain.dachain.common.codec.exception.CodecException;

// 하이브리드: ECDSA + ML-DSA 결합
public final class HybridScheme implements SignatureScheme {

    private final SignatureScheme classical = new Secp256k1Scheme();
    private final SignatureScheme postQuantum = new MlDsaScheme();

    // 개인키, 공개키 각각 두 개를 관리하는 하나의 서명자 생성
    @Override
    public Signer generateSigner() {
        return new HybridSigner(classical.generateSigner(), postQuantum.generateSigner());
    }

    @Override
    public boolean verify(final byte[] publicKey, final byte[] message, final byte[] signature) {
        try {
            ByteReader keys = ByteReader.of(publicKey);
            byte[] classicalKey = keys.readBytes(); // ECDSA 공개키를 읽는다.
            byte[] postQuantumKey = keys.readBytes(); // ML-DSA 공개키를 읽는다.
            keys.requireFullyConsumed(); // 추가 데이터가 존재하는가? : CodecException

            ByteReader signatures = ByteReader.of(signature);
            byte[] classicalSignature = signatures.readBytes(); // ECDSA 서명을 읽는다.
            byte[] postQuantumSignature = signatures.readBytes(); // ML-DSA 서명을 읽는다.
            signatures.requireFullyConsumed();

            return classical.verify(classicalKey, message, classicalSignature)
                    && postQuantum.verify(postQuantumKey, message, postQuantumSignature);
        } catch (CodecException e) {
            return false;
        }
    }

    // 두 바이트 배열 결합
    private static byte[] pair(final byte[] first, final byte[] second) {
        // codec 사용. 각 데이터 앞에 4바이트 길이 기록
        return new ByteWriter()
                .writeBytes(first)
                .writeBytes(second)
                .toByteArray();
    }

    private static final class HybridSigner implements Signer {

        private final Signer classical; // ECDSA 서명자
        private final Signer postQuantum; // ML-DSA 서명자
        private final byte[] publicKey; // 결합된 공개키

        private HybridSigner(final Signer classical, final Signer postQuantum) {
            this.classical = classical;
            this.postQuantum = postQuantum;
            this.publicKey = pair(classical.publicKey(), postQuantum.publicKey());
        }

        @Override
        public byte[] publicKey() {
            return publicKey.clone();
        }

        @Override
        public byte[] sign(final byte[] message) {
            return pair(classical.sign(message), postQuantum.sign(message));
        }
    }
}
