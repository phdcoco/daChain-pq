package hongik.blockchain.dachain.common.crypto;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Optional;

public final class MlDsaScheme extends JcaSignatureScheme {

    private static final String ALGORITHM = "ML-DSA-44";

    @Override
    KeyPair generateKeyPair() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(ALGORITHM).generateKeyPair();
    }

    @Override
    byte[] encodePublicKey(final PublicKey publicKey) {
        return publicKey.getEncoded();
    }

    @Override
    Optional<PublicKey> decodePublicKey(final byte[] encoded) throws NoSuchAlgorithmException {
        try {
            KeyFactory factory = KeyFactory.getInstance(ALGORITHM);
            // JDK의 X.509 인코딩 사용. 원본 키 1312바이트 + 헤더 22바이트
            return Optional.of(factory.generatePublic(new X509EncodedKeySpec(encoded)));
        } catch (InvalidKeySpecException e) {
            return Optional.empty();
        }
    }

    @Override
    Signature newSignature() throws NoSuchAlgorithmException {
        return Signature.getInstance(ALGORITHM);
    }
}
