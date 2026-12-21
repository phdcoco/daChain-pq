package hongik.blockchain.dachain.common.crypto;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MlDsaSchemeTest {

    private final MlDsaScheme scheme = new MlDsaScheme();

    @Test
    @DisplayName("ML-DSA-44의 공개키는 1334바이트, 서명은 2420바이트다")
    void hasExpectedSizes() {

        Signer signer = scheme.generateSigner();

        assertEquals(1334, signer.publicKey().length);
        assertEquals(2420, signer.sign("tx".getBytes(StandardCharsets.UTF_8)).length);
    }
}
