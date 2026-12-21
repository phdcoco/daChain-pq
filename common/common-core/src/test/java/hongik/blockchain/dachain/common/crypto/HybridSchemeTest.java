package hongik.blockchain.dachain.common.crypto;

import hongik.blockchain.dachain.common.codec.ByteReader;
import hongik.blockchain.dachain.common.codec.ByteWriter;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class HybridSchemeTest {

    private static final byte[] MESSAGE = "tx".getBytes(StandardCharsets.UTF_8);

    private final HybridScheme scheme = new HybridScheme();

    @Test
    @DisplayName("ECDSA 서명만 맞고 ML-DSA 서명이 틀리면 실패한다")
    void rejectsWhenOnlyClassicalPartIsValid() {

        Signer signer = scheme.generateSigner();
        Signer other = scheme.generateSigner();
        byte[][] own = split(signer.sign(MESSAGE));
        byte[][] foreign = split(other.sign(MESSAGE));

        byte[] mixed = join(own[0], foreign[1]);

        assertFalse(scheme.verify(signer.publicKey(), MESSAGE, mixed));
    }

    @Test
    @DisplayName("ML-DSA 서명만 맞고 ECDSA 서명이 틀리면 실패한다")
    void rejectsWhenOnlyPostQuantumPartIsValid() {

        Signer signer = scheme.generateSigner();
        Signer other = scheme.generateSigner();
        byte[][] own = split(signer.sign(MESSAGE));
        byte[][] foreign = split(other.sign(MESSAGE));

        byte[] mixed = join(foreign[0], own[1]);

        assertFalse(scheme.verify(signer.publicKey(), MESSAGE, mixed));
    }

    @Test
    @DisplayName("서명 뒤에 불필요한 바이트가 붙어 있으면 실패한다")
    void rejectsTrailingBytes() {

        Signer signer = scheme.generateSigner();
        byte[][] parts = split(signer.sign(MESSAGE));

        byte[] withTrailing = new ByteWriter()
                .writeBytes(parts[0])
                .writeBytes(parts[1])
                .writeByte(0)
                .toByteArray();

        assertFalse(scheme.verify(signer.publicKey(), MESSAGE, withTrailing));
    }

    private static byte[][] split(final byte[] signature) {
        ByteReader reader = ByteReader.of(signature);
        return new byte[][]{reader.readBytes(), reader.readBytes()};
    }

    private static byte[] join(final byte[] classical, final byte[] postQuantum) {
        return new ByteWriter().writeBytes(classical).writeBytes(postQuantum).toByteArray();
    }
}
