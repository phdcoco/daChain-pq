package hongik.blockchain.dachain.common.crypto;

import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.util.Optional;

abstract class JcaSignatureScheme implements SignatureScheme {

    // ECDSA와 ML-DSA는 java.security의 KeyPair를 사용
    @Override
    public final Signer generateSigner() {
        try {
            KeyPair keyPair = generateKeyPair();
            return new JcaSigner(keyPair.getPrivate(), encodePublicKey(keyPair.getPublic()));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public final boolean verify(final byte[] publicKey, final byte[] message, final byte[] signature) {
        try {
            Optional<PublicKey> key = decodePublicKey(publicKey);
            // 형식이 깨진 키는 false
            if (key.isEmpty()) {
                return false;
            }
            Signature verifier = newSignature();
            verifier.initVerify(key.get());
            verifier.update(message);
            return verifier.verify(signature);
        } catch (InvalidKeyException | SignatureException e) {
            return false; // 깨진 서명 -> false
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // 알고리즘 부재, 환경 문제로 판단하여 예외 처리
        }
    }

    abstract KeyPair generateKeyPair() throws GeneralSecurityException;

    abstract byte[] encodePublicKey(PublicKey publicKey);

    abstract Optional<PublicKey> decodePublicKey(byte[] encoded) throws NoSuchAlgorithmException;

    abstract Signature newSignature() throws NoSuchAlgorithmException;

    private final class JcaSigner implements Signer {

        private final PrivateKey privateKey;
        private final byte[] publicKey;

        private JcaSigner(final PrivateKey privateKey, final byte[] publicKey) {
            this.privateKey = privateKey;
            this.publicKey = publicKey.clone();
        }

        @Override
        public byte[] publicKey() {
            return publicKey.clone();
        }

        @Override
        public byte[] sign(final byte[] message) {
            try {
                Signature signer = newSignature();
                signer.initSign(privateKey);
                signer.update(message);
                return signer.sign();
            } catch (GeneralSecurityException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
