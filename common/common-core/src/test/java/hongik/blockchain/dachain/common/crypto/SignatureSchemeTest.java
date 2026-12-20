package hongik.blockchain.dachain.common.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignatureSchemeTest {

    private static final byte[] MESSAGE = Hash.sha256("tx".getBytes(StandardCharsets.UTF_8)).toBytes();

    @ParameterizedTest
    @DisplayName("서명한 키의 공개키로 검증하면 통과한다")
    @EnumSource(SignatureAlgorithm.class)
    void verifiesOwnSignature(final SignatureAlgorithm algorithm) {

        SignatureScheme scheme = algorithm.getScheme();
        Signer signer = scheme.generateSigner();

        byte[] signature = signer.sign(MESSAGE);

        assertTrue(scheme.verify(signer.publicKey(), MESSAGE, signature));
    }

    @ParameterizedTest
    @DisplayName("메시지가 1바이트라도 바뀌면 검증에 실패한다")
    @EnumSource(SignatureAlgorithm.class)
    void rejectsTamperedMessage(final SignatureAlgorithm algorithm) {

        SignatureScheme scheme = algorithm.getScheme();
        Signer signer = scheme.generateSigner();
        byte[] signature = signer.sign(MESSAGE);

        byte[] tampered = MESSAGE.clone();
        tampered[0] ^= 1;

        assertFalse(scheme.verify(signer.publicKey(), tampered, signature));
    }

    @ParameterizedTest
    @DisplayName("서명이 1바이트라도 바뀌면 검증에 실패한다")
    @EnumSource(SignatureAlgorithm.class)
    void rejectsTamperedSignature(final SignatureAlgorithm algorithm) {

        SignatureScheme scheme = algorithm.getScheme();
        Signer signer = scheme.generateSigner();
        byte[] signature = signer.sign(MESSAGE);

        signature[signature.length - 1] ^= 1;

        assertFalse(scheme.verify(signer.publicKey(), MESSAGE, signature));
    }

    @ParameterizedTest
    @DisplayName("다른 사람의 공개키로는 검증에 실패한다")
    @EnumSource(SignatureAlgorithm.class)
    void rejectsOtherPublicKey(final SignatureAlgorithm algorithm) {

        SignatureScheme scheme = algorithm.getScheme();
        Signer signer = scheme.generateSigner();
        Signer other = scheme.generateSigner();

        byte[] signature = signer.sign(MESSAGE);

        assertFalse(scheme.verify(other.publicKey(), MESSAGE, signature));
    }

    @ParameterizedTest
    @DisplayName("형식이 깨진 공개키나 서명은 예외 없이 실패로 판정한다")
    @EnumSource(SignatureAlgorithm.class)
    void rejectsMalformedInputWithoutThrowing(final SignatureAlgorithm algorithm) {

        SignatureScheme scheme = algorithm.getScheme();
        Signer signer = scheme.generateSigner();
        byte[] signature = signer.sign(MESSAGE);
        byte[] garbage = new byte[100];
        Arrays.fill(garbage, (byte) 0x7F);

        for (byte[] malformed : new byte[][]{new byte[0], new byte[33], garbage}) {
            assertFalse(scheme.verify(malformed, MESSAGE, signature));
            assertFalse(scheme.verify(signer.publicKey(), MESSAGE, malformed));
        }
    }
}
