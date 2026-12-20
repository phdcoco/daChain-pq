package hongik.blockchain.dachain.common.crypto;

import java.nio.charset.StandardCharsets;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Secp256k1SchemeTest {

    private static final byte[] MESSAGE = "tx".getBytes(StandardCharsets.UTF_8);

    private final Secp256k1Scheme scheme = new Secp256k1Scheme();

    @Test
    @DisplayName("공개키는 압축 형식 33바이트다")
    void encodesPublicKeyCompressed() {

        byte[] publicKey = scheme.generateSigner().publicKey();

        assertEquals(Secp256k1Scheme.PUBLIC_KEY_LENGTH, publicKey.length);
        assertTrue(publicKey[0] == 0x02 || publicKey[0] == 0x03);
    }

    @Test
    @DisplayName("같은 키로 같은 메시지에 서명하면 항상 같은 서명이 나온다(결정적 서명)")
    void signsDeterministically() {

        Signer signer = scheme.generateSigner();

        assertArrayEquals(signer.sign(MESSAGE), signer.sign(MESSAGE));
    }

    @Test
    @DisplayName("같은 키라도 비압축 형식 공개키는 거절한다")
    void rejectsUncompressedPublicKey() {

        Signer signer = scheme.generateSigner();
        byte[] signature = signer.sign(MESSAGE);
        byte[] uncompressed = ECNamedCurveTable.getParameterSpec("secp256k1")
                .getCurve()
                .decodePoint(signer.publicKey())
                .getEncoded(false);

        assertFalse(scheme.verify(uncompressed, MESSAGE, signature));
    }
}
