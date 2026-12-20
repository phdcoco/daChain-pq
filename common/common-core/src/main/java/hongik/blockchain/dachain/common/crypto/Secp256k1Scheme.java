package hongik.blockchain.dachain.common.crypto;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.InvalidKeySpecException;
import java.util.Optional;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.interfaces.ECPublicKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECNamedCurveParameterSpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.math.ec.ECPoint;

public final class Secp256k1Scheme extends JcaSignatureScheme {

    // 비압축 65바이트 대신 압축 33바이트를 표준으로 설정.
    static final int PUBLIC_KEY_LENGTH = 33;

    private static final String CURVE_NAME = "secp256k1";
    private static final String KEY_ALGORITHM = "EC";
    // 결정론적 ECDSA, 항상 같은 서명 (RFC 6979)
    private static final String SIGNATURE_ALGORITHM = "SHA256withECDDSA";
    private static final Provider PROVIDER = new BouncyCastleProvider();
    private static final ECNamedCurveParameterSpec CURVE = ECNamedCurveTable.getParameterSpec(CURVE_NAME);

    @Override
    KeyPair generateKeyPair() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(KEY_ALGORITHM, PROVIDER);
        generator.initialize(new ECGenParameterSpec(CURVE_NAME));
        return generator.generateKeyPair();
    }

    @Override
    byte[] encodePublicKey(final PublicKey publicKey) {
        return ((ECPublicKey) publicKey).getQ().getEncoded(true);
    }

    @Override
    Optional<PublicKey> decodePublicKey(final byte[] encoded) throws NoSuchAlgorithmException {
        if (encoded.length != PUBLIC_KEY_LENGTH) {
            return Optional.empty();
        }
        try {
            ECPoint point = CURVE.getCurve().decodePoint(encoded);
            KeyFactory factory = KeyFactory.getInstance(KEY_ALGORITHM, PROVIDER);
            return Optional.of(factory.generatePublic(new ECPublicKeySpec(point, CURVE)));
        } catch (IllegalArgumentException | InvalidKeySpecException e) {
            return Optional.empty();
        }
    }

    @Override
    Signature newSignature() throws NoSuchAlgorithmException {
        return Signature.getInstance(SIGNATURE_ALGORITHM, PROVIDER);
    }
}
